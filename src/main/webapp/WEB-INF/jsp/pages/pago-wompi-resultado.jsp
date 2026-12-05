<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5 text-center" style="max-width: 600px;">
    <div class="card card-bodegazo p-5">
      <c:choose>
        <c:when test="${pago.estado == 'APPROVED' && not empty pago.ventaId}">
          <i class="bi bi-check-circle-fill text-success display-4 mb-3"></i>
          <h1 class="h4 fw-bold">¡Pago recibido!</h1>
          <p class="text-muted">Gracias. <c:choose><c:when test="${not empty pago.pedidoId}">Wompi confirmó el pago de tu pedido y ya lo vamos a preparar.</c:when><c:otherwise>Tu cotización #<c:out value="${pago.cotizacionId}"/> quedó pagada y ya estamos alistando tu pedido.</c:otherwise></c:choose></p>
        </c:when>
        <c:when test="${pago.estado == 'APPROVED'}">
          <i class="bi bi-check-circle-fill text-success display-4 mb-3"></i>
          <h1 class="h4 fw-bold">Pago recibido</h1>
          <p class="text-muted">Recibimos tu pago. Un asesor revisará tu pedido y se comunicará contigo.</p>
        </c:when>
        <c:when test="${pago.estado == 'DECLINED' || pago.estado == 'VOIDED' || pago.estado == 'ERROR'}">
          <i class="bi bi-x-circle-fill text-danger display-4 mb-3"></i>
          <h1 class="h4 fw-bold">El pago no se pudo completar</h1>
          <p class="text-muted">No se hizo ningún cobro. Puedes intentarlo de nuevo desde <c:out value="${not empty pago.pedidoId ? 'Mis pedidos' : 'tu cotización'}"/> o pagar en la bodega.</p>
        </c:when>
        <c:otherwise>
          <i class="bi bi-hourglass-split text-accent display-4 mb-3"></i>
          <h1 class="h4 fw-bold">Estamos esperando la confirmación</h1>
          <p class="text-muted">Algunos pagos (como PSE) tardan unos minutos. Cuando Wompi lo confirme, lo verás reflejado automáticamente.</p>
        </c:otherwise>
      </c:choose>

      <c:choose>
        <c:when test="${not empty pago.pedidoId}">
          <a href="${pageContext.request.contextPath}/pedidos/${pago.pedidoId}" class="btn btn-accent mt-3">Ver mi pedido</a>
        </c:when>
        <c:when test="${not empty pago}">
          <a href="${pageContext.request.contextPath}/cotizaciones/${pago.cotizacionId}" class="btn btn-accent mt-3">Ver mi cotización</a>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/cotizaciones" class="btn btn-accent mt-3">Ver mis cotizaciones</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
