<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5 text-center" style="max-width: 560px;">
    <div class="card card-bodegazo p-5">
      <div class="spinner-border text-accent mx-auto mb-3" role="status" aria-hidden="true"></div>
      <h1 class="h4 fw-bold mb-2">Te estamos llevando a Wompi</h1>
      <p class="text-muted mb-4">Ahí puedes pagar <c:choose><c:when test="${not empty pedidoId}">el pedido <c:out value="${pedidoNumero}"/></c:when><c:otherwise>la cotización #<c:out value="${cotizacionId}"/></c:otherwise></c:choose> de forma segura con tarjeta, PSE, Nequi o Bancolombia.</p>

      <%-- Web Checkout de Wompi: formulario GET con la firma de integridad calculada en el servidor. --%>
      <form id="formWompi" action="<c:out value='${checkoutUrl}'/>" method="GET">
        <input type="hidden" name="public-key" value="<c:out value='${publicKey}'/>"/>
        <input type="hidden" name="currency" value="COP"/>
        <input type="hidden" name="amount-in-cents" value="<c:out value='${montoCentavos}'/>"/>
        <input type="hidden" name="reference" value="<c:out value='${referencia}'/>"/>
        <input type="hidden" name="signature:integrity" value="<c:out value='${firma}'/>"/>
        <input type="hidden" name="redirect-url" value="<c:out value='${redirectUrl}'/>"/>
        <button type="submit" class="btn btn-accent btn-lg w-100">
          <i class="bi bi-credit-card-fill me-1"></i> Ir a pagar
        </button>
      </form>
      <c:choose>
        <c:when test="${not empty pedidoId}"><a href="${pageContext.request.contextPath}/pedidos/${pedidoId}" class="btn btn-link mt-2">Volver al pedido</a></c:when>
        <c:otherwise><a href="${pageContext.request.contextPath}/cotizaciones/${cotizacionId}" class="btn btn-link mt-2">Volver a la cotización</a></c:otherwise>
      </c:choose>
    </div>
  </div>
</main>

<script>
  // Envía el formulario solo, para que el cliente no tenga que pulsar otra vez.
  document.getElementById('formWompi').submit();
</script>
<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
