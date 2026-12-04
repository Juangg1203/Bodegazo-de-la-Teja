<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-4">
      <div>
        <h1 class="fw-bold mb-1">Factura <c:out value="${numero}"/></h1>
        <p class="text-muted mb-0"><i class="bi bi-truck me-1"></i><c:out value="${proveedor}"/> · <c:out value="${fecha}"/></p>
      </div>
      <a href="${pageContext.request.contextPath}/inventario/facturas" class="btn btn-outline-accent">
        <i class="bi bi-arrow-left me-1"></i> Facturas
      </a>
    </div>

    <div class="card card-bodegazo p-0 overflow-hidden">
      <div class="table-responsive">
        <table class="table align-middle mb-0">
          <thead class="table-light">
            <tr><th>Producto</th><th class="text-end">Cantidad</th><th class="text-end">Costo unitario</th><th class="text-end">Subtotal</th></tr>
          </thead>
          <tbody>
            <c:forEach var="e" items="${lineas}">
              <tr>
                <td><c:out value="${e.producto.nombre}"/> <span class="text-muted small">(<c:out value="${e.producto.codigo}"/>)</span></td>
                <td class="text-end"><c:out value="${e.cantidad}"/></td>
                <td class="text-end">$<fmt:formatNumber value="${e.costoUnitario}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
                <td class="text-end fw-semibold">$<fmt:formatNumber value="${e.cantidad * e.costoUnitario}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
              </tr>
            </c:forEach>
          </tbody>
          <tfoot>
            <tr><td colspan="3" class="text-end fw-bold">Total</td>
              <td class="text-end fs-5 fw-bold">$<fmt:formatNumber value="${total}" type="number" groupingUsed="true" maxFractionDigits="0"/></td></tr>
          </tfoot>
        </table>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
