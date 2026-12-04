// Bodegazo de la Teja - script principal del sitio
// Sin dependencias extra: solo Bootstrap (ya incluido) y JavaScript nativo.

document.addEventListener('DOMContentLoaded', function () {

    var reducirMovimiento = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;

    // ============ 1. Cierra las alertas automáticamente ============
    document.querySelectorAll('.alert-dismissible').forEach(function (alertEl) {
        setTimeout(function () {
            const alert = bootstrap.Alert.getOrCreateInstance(alertEl);
            alert.close();
        }, 5000);
    });

    // ============ 2. Barra de carga al navegar o enviar formularios ============
    const barra = document.createElement('div');
    barra.id = 'barra-carga';
    document.body.appendChild(barra);

    function mostrarBarraCarga() {
        barra.classList.add('activa');
    }

    // Se activa al hacer clic en cualquier enlace interno normal
    document.addEventListener('click', function (e) {
        const link = e.target.closest('a');
        if (!link) return;
        const href = link.getAttribute('href');
        if (!href || href.startsWith('#') || href.startsWith('javascript:')) return;
        if (href.startsWith('mailto:') || href.startsWith('tel:')) return;
        if (link.target === '_blank' || link.hasAttribute('download')) return;
        if (e.ctrlKey || e.metaKey || e.shiftKey) return; // abrir en pestaña nueva, no interceptar
        mostrarBarraCarga();
    });

    // Se activa al enviar cualquier formulario
    document.addEventListener('submit', function () {
        mostrarBarraCarga();
    });

    // Si el usuario vuelve con el botón "atrás", la página puede salir de la
    // caché del navegador con la barra todavía activa: se reinicia.
    window.addEventListener('pageshow', function (e) {
        if (e.persisted) barra.classList.remove('activa');
    });

    // ============ 3. Botones que muestran "Procesando..." al enviar un formulario ============
    document.querySelectorAll('form').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            const boton = form.querySelector('button[type="submit"]');
            if (!boton || boton.disabled) return;

            // Si el formulario es inválido (validación HTML5), no bloqueamos el botón
            if (form.checkValidity && !form.checkValidity()) return;

            const textoOriginal = boton.innerHTML;
            boton.dataset.textoOriginal = textoOriginal;
            boton.disabled = true;
            boton.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Procesando...';
        });
    });

    // ============ 4. Barra de navegación: se compacta al bajar + progreso de lectura ============
    const navbar = document.querySelector('.bodegazo-navbar');
    const btnArriba = document.getElementById('btnArriba');
    let pendiente = false;

    function alDesplazar() {
        pendiente = false;
        const y = window.scrollY || document.documentElement.scrollTop;
        const alto = document.documentElement.scrollHeight - window.innerHeight;
        if (navbar) {
            navbar.classList.toggle('is-scrolled', y > 24);
            navbar.style.setProperty('--bz-progreso', alto > 0 ? Math.min(y / alto, 1).toFixed(3) : 0);
        }
        if (btnArriba) btnArriba.classList.toggle('visible', y > 600);
    }

    window.addEventListener('scroll', function () {
        if (!pendiente) {
            pendiente = true;
            window.requestAnimationFrame(alDesplazar);
        }
    }, { passive: true });
    alDesplazar();

    if (btnArriba) {
        btnArriba.addEventListener('click', function () {
            window.scrollTo({ top: 0, behavior: reducirMovimiento ? 'auto' : 'smooth' });
        });
    }

    // ============ 5. Marca el enlace activo del menú según la página actual ============
    if (navbar) {
        const ruta = window.location.pathname.replace(/\/+$/, '');
        navbar.querySelectorAll('.navbar-nav > .nav-item > a.nav-link[href]').forEach(function (link) {
            const href = link.getAttribute('href');
            if (!href || href === '#') return;
            const destino = new URL(href, window.location.origin).pathname.replace(/\/+$/, '');
            if (destino && ruta === destino) {
                link.classList.add('active');
                link.setAttribute('aria-current', 'page');
            }
        });
        // "Productos" (menú desplegable) queda activo en el catálogo y el detalle de producto
        if (/\/(tejas-upvc|impermeabilizantes|productos)(\/|$)/.test(ruta)) {
            const prod = document.getElementById('productosMenu');
            if (prod) prod.classList.add('active');
        }
        if (/\/calculadora-/.test(ruta)) {
            const calc = document.getElementById('calcMenu');
            if (calc) calc.classList.add('active');
        }
    }

    // ============ 6. Aparición progresiva al hacer scroll ============
    // Se marcan automáticamente las tarjetas y bloques de contenido; cualquier
    // bloque también puede pedirlo a mano con la clase "reveal".
    const AUTO_REVEAL = [
        'main .reveal',
        'main .card-bodegazo',
        'main .feature',
        'main .section-head',
        'main .action-tile',
        'main .banda-oscura',
        'main .cta-final',
        'main .contacto-item',
        'main .estado-vacio'
    ].join(',');

    const elementos = Array.prototype.filter.call(document.querySelectorAll(AUTO_REVEAL), function (el) {
        // Los héroes ya tienen su propia animación de entrada, y lo "pegajoso"
        // (sticky) no debe llevar transform.
        return !el.closest('.home-hero, .hero-section, .no-reveal') && !el.classList.contains('sticky-top');
    });

    if (!reducirMovimiento && 'IntersectionObserver' in window && elementos.length) {
        // Escalonado suave entre columnas hermanas (máx. 5 pasos de 70 ms)
        elementos.forEach(function (el) {
            el.classList.add('reveal');
            const padre = el.parentElement;
            const indice = padre && padre.parentElement
                ? Array.prototype.indexOf.call(padre.parentElement.children, padre)
                : 0;
            el.style.setProperty('--reveal-delay', (Math.max(indice, 0) % 5) * 70 + 'ms');
        });

        const observador = new IntersectionObserver(function (entradas) {
            entradas.forEach(function (entrada) {
                if (!entrada.isIntersecting) return;
                const el = entrada.target;
                el.classList.add('is-visible');
                observador.unobserve(el);
                // Al terminar se quitan las clases, así el hover vuelve a sus transiciones propias
                setTimeout(function () {
                    el.classList.remove('reveal', 'is-visible');
                    el.style.removeProperty('--reveal-delay');
                }, 1100);
            });
        }, { threshold: 0.12, rootMargin: '0px 0px -40px 0px' });

        elementos.forEach(function (el) { observador.observe(el); });
    } else {
        elementos.forEach(function (el) { el.classList.remove('reveal'); });
    }

    // ============ 7. Imágenes del catálogo: brillo mientras cargan, aparición suave al terminar ============
    document.querySelectorAll('img[data-carga]').forEach(function (img) {
        const marco = img.closest('.carga-img');
        function lista() {
            img.classList.remove('img-cargando');
            if (marco) marco.classList.add('cargada');
        }
        if (img.complete && img.naturalWidth > 0) {
            lista();
        } else {
            img.classList.add('img-cargando');
            img.addEventListener('load', lista);
            img.addEventListener('error', lista);
        }
    });

    // ============ 8. Mostrar / ocultar contraseña ============
    document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const input = document.getElementById(btn.getAttribute('data-toggle-password'));
            if (!input) return;
            const mostrar = input.type === 'password';
            input.type = mostrar ? 'text' : 'password';
            btn.setAttribute('aria-label', mostrar ? 'Ocultar contraseña' : 'Mostrar contraseña');
            const icono = btn.querySelector('.bi');
            if (icono) icono.className = mostrar ? 'bi bi-eye-slash' : 'bi bi-eye';
        });
    });

    // ============ 9. Cierra el menú del celular al elegir una opción ============
    const menu = document.getElementById('navMenu');
    if (menu) {
        menu.addEventListener('click', function (e) {
            const link = e.target.closest('a:not(.dropdown-toggle)');
            if (!link || window.innerWidth >= 992) return;
            const colapso = bootstrap.Collapse.getInstance(menu);
            if (colapso) colapso.hide();
        });
    }
});
