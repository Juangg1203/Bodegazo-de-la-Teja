package com.bodegazo.ferreteria.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.InMemoryTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Configuración central de Spring Security.
 *
 * Roles del sistema:
 *  - ROLE_CLIENTE
 *  - ROLE_EMPLEADO
 *  - ROLE_JEFE_BODEGA
 *  - ROLE_ADMINISTRADOR
 *
 * La autenticación real contra la tabla "usuarios" se realiza mediante
 * CustomUserDetailsService + DaoAuthenticationProvider (ver más abajo).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    private static final String[] RECURSOS_PUBLICOS = {
            "/", "/inicio", "/nosotros", "/contacto",
            "/productos", "/productos/**",
            "/impermeabilizantes", "/impermeabilizantes/**",
            "/tejas-upvc", "/tejas-upvc/**",
            "/login", "/registro", "/recuperar-password",
            "/error/**", "/mantenimiento",
            "/static/**", "/css/**", "/js/**", "/vendor/**", "/images/**", "/icons/**", "/fonts/**",
            // Fotos de productos subidas por el admin: se muestran en el catálogo
            // público (productos-lista.jsp, producto-detalle.jsp), así que el
            // navegador debe poder cargarlas SIN estar autenticado. Si no están
            // aquí, un visitante anónimo que entra al catálogo dispara una
            // petición bloqueada hacia /uploads/xxx.webp; Spring Security la
            // guarda como "última URL pedida" (RequestCache) y, al loguearse,
            // defaultSuccessUrl(..., false) termina redirigiendo a ESA imagen
            // en vez de al dashboard — la pantalla llena de imagen que se veía
            // tras iniciar sesión salía de aquí.
            "/uploads/**",
            "/webjars/**", "/favicon.ico", "/robots.txt", "/sitemap.xml"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    /**
     * Conecta el CustomUserDetailsService (consulta la tabla "usuarios")
     * con el PasswordEncoder BCrypt para validar credenciales.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PersistentTokenRepository persistentTokenRepository() {
        // NOTA: para producción se recomienda JdbcTokenRepositoryImpl contra la
        // tabla "usuarios_remember_me_tokens" (incluida en el script SQL).
        return new InMemoryTokenRepositoryImpl();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                // Los forwards internos (ej. hacia /WEB-INF/jsp/... al renderizar una
                // vista JSP) no deben re-evaluarse como si fueran una petición nueva
                // del navegador — si no, cualquier página (hasta las públicas) termina
                // bloqueada porque /WEB-INF/jsp/** nunca coincide con las rutas
                // públicas declaradas más abajo.
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR, DispatcherType.INCLUDE).permitAll()
                .requestMatchers(RECURSOS_PUBLICOS).permitAll()
                // Wompi avisa aquí el resultado de los pagos; no trae sesión,
                // su autenticidad se verifica con el checksum del evento.
                .requestMatchers(HttpMethod.POST, "/pagos/wompi/eventos").permitAll()
                // Remisión compartida por WhatsApp: el enlace lleva una firma
                // imposible de adivinar, así la bodega la abre sin iniciar sesión.
                .requestMatchers(HttpMethod.GET, "/remision/*/*").permitAll()
                .requestMatchers("/dashboard/**").authenticated()
                .requestMatchers("/perfil/**").authenticated()
                .requestMatchers("/calculadora-mantos", "/calculadora-tejas", "/calculadora-tejas/pdf")
                    .hasRole("EMPLEADO")
                .requestMatchers("/plan-cortes", "/plan-cortes/pdf-bodeguero")
                    .hasRole("JEFE_BODEGA")
                .requestMatchers("/cotizaciones/**").hasAnyRole("CLIENTE", "EMPLEADO", "JEFE_BODEGA", "ADMINISTRADOR")
                .requestMatchers("/ventas/**").hasAnyRole("EMPLEADO", "JEFE_BODEGA", "ADMINISTRADOR")
                .requestMatchers("/inventario/**").hasAnyRole("JEFE_BODEGA", "ADMINISTRADOR")
                .requestMatchers("/usuarios/**", "/configuracion/**", "/reportes/**").hasRole("ADMINISTRADOR")
                .requestMatchers("/administracion/**").hasAnyRole("ADMINISTRADOR", "JEFE_BODEGA")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("password")
                // alwaysUse=true: siempre aterriza en /dashboard tras loguearse,
                // sin importar si el navegador tenía guardada por ahí alguna otra
                // petición (imagen, recurso estático, etc.) antes del login. Es
                // el resguardo adicional para que el bug de la imagen de pantalla
                // completa no pueda repetirse con ningún otro recurso público.
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID", "remember-me")
                .permitAll()
            )
            .rememberMe(remember -> remember
                .key("bodegazoRememberMeKey")
                .tokenRepository(persistentTokenRepository())
                .tokenValiditySeconds(1209600) // 14 días
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                // NOTA: se quitó maximumSessions(1) temporalmente. Combinado con los
                // reinicios en caliente de Spring DevTools durante desarrollo, el
                // registro de sesiones en memoria queda inconsistente con las cookies
                // ya emitidas por el navegador y puede producir un bucle de
                // redirección hacia /login. Se puede volver a activar cuando ya no
                // se dependa del hot-reload (por ejemplo, en producción).
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/error/403")
            )
            // CSRF habilitado por defecto (protección para todos los formularios JSP),
            // salvo el aviso de Wompi, que llega desde sus servidores.
            .csrf(csrf -> csrf.ignoringRequestMatchers("/pagos/wompi/eventos"))
            // XSS: mitigado mediante escape automático en JSTL <c:out> y cabeceras
            // de seguridad por defecto de Spring Security (X-Content-Type-Options,
            // X-Frame-Options, etc.), configuradas a continuación.
            .headers(headers -> headers
                .contentTypeOptions(contentType -> {})
                .frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }
}
