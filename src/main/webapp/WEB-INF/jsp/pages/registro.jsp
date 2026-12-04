<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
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
          <h2>Crea tu cuenta y cotiza en minutos.</h2>
          <p class="mb-0">Con tu cuenta puedes armar cotizaciones desde el catálogo, consultarlas cuando quieras y ver tus compras.</p>
          <ul>
            <li><i class="bi bi-check-circle-fill"></i> Cotizaciones a tu nombre</li>
            <li><i class="bi bi-check-circle-fill"></i> Historial de compras y cotizaciones</li>
            <li><i class="bi bi-check-circle-fill"></i> Asesoría técnica en cada compra</li>
          </ul>
        </div>
        <p class="small mb-0 mt-4">¿Ya tienes cuenta? <a href="${pageContext.request.contextPath}/login" class="text-white fw-bold">Inicia sesión</a></p>
      </aside>

      <div class="auth-form">
        <span class="eyebrow">Registro</span>
        <h3 class="fw-bold mt-2 mb-1">Crear cuenta</h3>
        <p class="text-muted mb-4">Completa tus datos para registrarte como cliente.</p>

        <c:if test="${not empty error}">
          <div class="alert alert-danger" role="alert">
            <i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/>
          </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/registro" method="post">
          <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
          <div class="row g-3">
            <div class="col-md-6">
              <label for="nombre" class="form-label">Nombre</label>
              <input type="text" class="form-control ${not empty errores.nombre ? 'is-invalid' : ''}" id="nombre" name="nombre" placeholder="Tu nombre" value="${fn:escapeXml(form.nombre)}" required maxlength="80" autocomplete="given-name" autofocus>
              <c:if test="${not empty errores.nombre}"><div class="invalid-feedback d-block"><c:out value="${errores.nombre}"/></div></c:if>
            </div>
            <div class="col-md-6">
              <label for="apellido" class="form-label">Apellido</label>
              <input type="text" class="form-control ${not empty errores.apellido ? 'is-invalid' : ''}" id="apellido" name="apellido" placeholder="Tu apellido" value="${fn:escapeXml(form.apellido)}" required maxlength="80" autocomplete="family-name">
              <c:if test="${not empty errores.apellido}"><div class="invalid-feedback d-block"><c:out value="${errores.apellido}"/></div></c:if>
            </div>
            <div class="col-5 col-md-4">
              <label for="tipoDocumento" class="form-label">Tipo doc.</label>
              <select class="form-select" id="tipoDocumento" name="tipoDocumento" required>
                <option value="CC" ${form.tipoDocumento == 'CC' ? 'selected' : ''}>CC</option>
                <option value="CE" ${form.tipoDocumento == 'CE' ? 'selected' : ''}>CE</option>
                <option value="NIT" ${form.tipoDocumento == 'NIT' ? 'selected' : ''}>NIT</option>
                <option value="PAS" ${form.tipoDocumento == 'PAS' ? 'selected' : ''}>Pasaporte</option>
              </select>
            </div>
            <div class="col-7 col-md-8">
              <label for="numeroDocumento" class="form-label">Número de documento</label>
              <input type="text" class="form-control ${not empty errores.numeroDocumento ? 'is-invalid' : ''}" id="numeroDocumento" name="numeroDocumento" placeholder="Ej.: 1098765432" value="${fn:escapeXml(form.numeroDocumento)}" required maxlength="30" inputmode="numeric">
              <c:if test="${not empty errores.numeroDocumento}"><div class="invalid-feedback d-block"><c:out value="${errores.numeroDocumento}"/></div></c:if>
            </div>
            <div class="col-md-6">
              <label for="correo" class="form-label">Correo electrónico</label>
              <input type="email" class="form-control ${not empty errores.correo ? 'is-invalid' : ''}" id="correo" name="correo" placeholder="tucorreo@ejemplo.com" value="${fn:escapeXml(form.correo)}" required maxlength="150" autocomplete="email">
              <c:if test="${not empty errores.correo}"><div class="invalid-feedback d-block"><c:out value="${errores.correo}"/></div></c:if>
            </div>
            <div class="col-md-6">
              <label for="telefono" class="form-label">Teléfono / WhatsApp <span class="text-muted fw-normal">(opcional)</span></label>
              <input type="tel" class="form-control ${not empty errores.telefono ? 'is-invalid' : ''}" id="telefono" name="telefono" placeholder="Ej.: 3001234567" value="${fn:escapeXml(form.telefono)}" maxlength="20" autocomplete="tel">
              <c:if test="${not empty errores.telefono}"><div class="invalid-feedback d-block"><c:out value="${errores.telefono}"/></div></c:if>
            </div>
            <div class="col-md-6">
              <label for="password" class="form-label">Contraseña</label>
              <div class="campo-password">
              <input type="password" class="form-control ${not empty errores.password ? 'is-invalid' : ''}" id="password" name="password" placeholder="Mínimo 8 caracteres" required minlength="8" maxlength="72" autocomplete="new-password">
              <button type="button" class="password-toggle" data-toggle-password="password" aria-label="Mostrar contraseña"><i class="bi bi-eye"></i></button>
              </div>
              <c:if test="${not empty errores.password}"><div class="invalid-feedback d-block"><c:out value="${errores.password}"/></div></c:if>
            </div>
            <div class="col-md-6">
              <label for="confirmarPassword" class="form-label">Confirmar contraseña</label>
              <input type="password" class="form-control ${not empty errores.confirmarPassword ? 'is-invalid' : ''}" id="confirmarPassword" name="confirmarPassword" placeholder="Repite la contraseña" required minlength="8" maxlength="72" autocomplete="new-password">
              <c:if test="${not empty errores.confirmarPassword}"><div class="invalid-feedback d-block"><c:out value="${errores.confirmarPassword}"/></div></c:if>
            </div>
          </div>

          <button type="submit" class="btn btn-accent btn-lg w-100 mt-4">
            <i class="bi bi-person-plus-fill me-1"></i> Crear mi cuenta
          </button>
        </form>

        <p class="text-center text-muted small mt-4 mb-0">
          ¿Ya tienes cuenta? <a href="${pageContext.request.contextPath}/login" class="fw-bold">Inicia sesión</a>
        </p>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
