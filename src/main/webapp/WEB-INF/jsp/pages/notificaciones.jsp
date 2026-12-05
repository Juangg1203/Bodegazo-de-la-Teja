<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5" style="max-width: 820px;">
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4">
      <h1 class="fw-bold mb-0"><i class="bi bi-bell-fill text-accent me-2"></i>Avisos</h1>
      <form action="${pageContext.request.contextPath}/notificaciones/leidas" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <button class="btn btn-sm btn-outline-accent"><i class="bi bi-check2-all me-1"></i>Marcar todo como leído</button>
      </form>
    </div>
    <div class="card card-bodegazo p-0 overflow-hidden">
      <c:forEach var="n" items="${notificaciones}">
        <a class="d-block text-decoration-none text-reset border-bottom p-3 aviso-item ${n.leida ? '' : 'no-leida'}"
           href="${pageContext.request.contextPath}${esPersonal ? '/administracion/pedidos/' : '/pedidos/'}${n.pedidoId}">
          <div class="d-flex justify-content-between gap-3">
            <strong><c:out value="${n.titulo}"/></strong>
            <span class="small text-muted text-nowrap"><c:out value="${n.fechaTexto}"/></span>
          </div>
          <div class="small"><c:out value="${n.mensaje}"/></div>
        </a>
      </c:forEach>
      <c:if test="${empty notificaciones}"><p class="text-muted text-center py-5 mb-0">No tienes avisos.</p></c:if>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
