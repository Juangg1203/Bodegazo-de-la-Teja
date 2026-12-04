<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main class="auth-wrap">
  <div class="container">
    <div class="auth-shell">
      <aside class="auth-lado">
        <div>
          <span class="brand-chip">
            <img src="${pageContext.request.contextPath}/images/logo-bodegazo.png" alt="Bodegazo de la Teja" height="46">
          </span>
          <h2>Tu cubierta, bien calculada y bien asesorada.</h2>
          <p class="mb-0">Accede a tu cuenta para cotizar productos, consultar tus cotizaciones y seguir tus compras.</p>
          <ul>
            <li><i class="bi bi-check-circle-fill"></i> Cotizaciones personalizadas</li>
            <li><i class="bi bi-check-circle-fill"></i> Historial de compras y cotizaciones</li>
            <li><i class="bi bi-check-circle-fill"></i> Acompañamiento técnico en cada compra</li>
          </ul>
        </div>
        <p class="small mb-0 mt-4">¿Necesitas ayuda? <a href="https://wa.me/57${empresaWhatsapp}" target="_blank" rel="noopener" class="text-white fw-bold">Escríbenos por WhatsApp</a></p>
      </aside>

      <div class="auth-form">
        <span class="eyebrow">Bienvenido</span>
        <h3 class="fw-bold mt-2 mb-1">Iniciar sesión</h3>
        <p class="text-muted mb-4">Accede a tu cuenta de Bodegazo de la Teja</p>

        <c:if test="${not empty error}">
          <div class="alert alert-danger" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/>
          </div>
        </c:if>
        <c:if test="${not empty mensaje}">
          <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="bi bi-check-circle-fill me-2"></i><c:out value="${mensaje}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
          </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post">
          <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

          <div class="mb-3">
            <label for="correo" class="form-label">Correo electrónico</label>
            <div class="input-group">
              <span class="input-group-text"><i class="bi bi-envelope"></i></span>
              <input type="email" class="form-control" id="correo" name="correo" placeholder="tucorreo@ejemplo.com" autocomplete="username" required autofocus>
            </div>
          </div>
          <div class="mb-3">
            <label for="password" class="form-label">Contraseña</label>
            <div class="input-group">
              <span class="input-group-text"><i class="bi bi-lock"></i></span>
              <div class="campo-password flex-grow-1">
                <input type="password" class="form-control" id="password" name="password" placeholder="••••••••" autocomplete="current-password" required style="border-top-left-radius:0;border-bottom-left-radius:0;">
                <button type="button" class="password-toggle" data-toggle-password="password" aria-label="Mostrar contraseña"><i class="bi bi-eye"></i></button>
              </div>
            </div>
          </div>
          <div class="form-check mb-4">
            <input class="form-check-input" type="checkbox" id="remember-me" name="remember-me">
            <label class="form-check-label" for="remember-me">Recordarme</label>
          </div>
          <button type="submit" class="btn btn-accent btn-lg w-100">
            <i class="bi bi-box-arrow-in-right me-1"></i> Iniciar sesión
          </button>
        </form>

        <div class="divider-cumbrera my-4" aria-hidden="true">
          <svg viewBox="0 0 34 16"><path d="M1 15 17 2l16 13" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
        </div>

        <p class="text-center text-muted small mb-0">
          ¿Aún no tienes cuenta? <a href="${pageContext.request.contextPath}/registro" class="fw-bold">Regístrate aquí</a>
        </p>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
