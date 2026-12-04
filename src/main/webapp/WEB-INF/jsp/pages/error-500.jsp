<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>
<main>
  <div class="container error-page">
    <div class="divider-cumbrera mb-4" aria-hidden="true"><svg viewBox="0 0 34 16"><path d="M1 15 17 2l16 13" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/></svg></div>
    <div class="error-code">500</div>
    <h2 class="fw-bold mb-3">Ocurrió un error inesperado</h2>
    <p class="text-muted mb-4">Nuestro equipo ya fue notificado. Intenta de nuevo en unos minutos.</p>
    <div class="d-flex flex-wrap justify-content-center gap-2">
      <a href="${pageContext.request.contextPath}/inicio" class="btn btn-accent">
        <i class="bi bi-house-door-fill me-1"></i> Volver al inicio
      </a>
      <a href="javascript:history.back()" class="btn btn-outline-accent">
        <i class="bi bi-arrow-left me-1"></i> Página anterior
      </a>
    </div>
  </div>
</main>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
