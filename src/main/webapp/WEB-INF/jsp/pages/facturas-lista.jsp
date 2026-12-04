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
        <h1 class="fw-bold mb-1"><i class="bi bi-receipt-cutoff text-accent me-2"></i>Facturas de ingreso</h1>
        <p class="text-muted mb-0">Mercancía que llega de los proveedores. Cada factura registrada suma al stock.</p>
      </div>
      <a href="${pageContext.request.contextPath}/inventario" class="btn btn-outline-accent">
        <i class="bi bi-box-seam me-1"></i> Ver inventario
      </a>
    </div>

    <c:if test="${not empty mensaje}">
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i><c:out value="${mensaje}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/></div>
    </c:if>

    <div class="row g-4 mb-5">
      <div class="col-lg-7">
        <form class="card card-bodegazo p-4 h-100" method="post" enctype="multipart/form-data" data-subir-foto
              action="${pageContext.request.contextPath}/inventario/facturas/leer?${_csrf.parameterName}=${_csrf.token}">
          <h5 class="fw-bold mb-3"><i class="bi bi-camera-fill text-accent me-2"></i>Nueva factura desde foto</h5>
          <label class="d-block border border-2 rounded-3 p-4 text-center" style="border-style:dashed !important; cursor:pointer;">
            <i class="bi bi-file-earmark-image fs-1 text-accent d-block mb-2"></i>
            <span class="fw-semibold">Toca aquí para tomar la foto de la factura</span>
            <span class="d-block small text-muted">Se leen proveedor, número, fecha y productos</span>
            <input type="file" name="foto" accept="image/*" capture="environment" class="d-none" required>
          </label>
          <div class="text-center my-3" data-vista-previa></div>
          <button type="submit" class="btn btn-accent w-100 py-3" disabled>
            <i class="bi bi-magic me-1"></i> Leer la factura
          </button>
          <c:if test="${not lecturaDisponible}">
            <div class="alert alert-warning small mt-3 mb-0">
              <i class="bi bi-info-circle me-1"></i>La lectura automática aún no está activada: la foto se mostrará al lado y escribes las líneas mirándola.
            </div>
          </c:if>
        </form>
      </div>
      <div class="col-lg-5">
        <div class="card card-bodegazo p-4 h-100 d-flex flex-column justify-content-center text-center">
          <i class="bi bi-pencil-square fs-1 text-accent mb-2"></i>
          <h6 class="fw-bold">¿Sin foto?</h6>
          <p class="small text-muted">Registra la factura escribiendo las líneas a mano.</p>
          <a href="${pageContext.request.contextPath}/inventario/facturas/nueva" class="btn btn-outline-accent">Escribir factura</a>
        </div>
      </div>
    </div>

    <h5 class="titulo-seccion"><i class="bi bi-clock-history text-accent"></i>Facturas registradas</h5>
    <c:choose>
      <c:when test="${empty facturas}">
        <div class="alert alert-light border"><i class="bi bi-info-circle text-accent me-2"></i>Todavía no hay facturas registradas.</div>
      </c:when>
      <c:otherwise>
        <div class="card card-bodegazo p-0 overflow-hidden">
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr><th>Factura</th><th>Proveedor</th><th>Fecha</th><th class="text-center">Líneas</th><th class="text-end">Total</th><th></th></tr>
              </thead>
              <tbody>
                <c:forEach var="f" items="${facturas}">
                  <tr>
                    <td class="fw-semibold"><c:out value="${f.numeroFactura}"/></td>
                    <td><c:out value="${empty f.proveedor ? '—' : f.proveedor}"/></td>
                    <td><c:out value="${f.fechaFormateada}"/></td>
                    <td class="text-center"><c:out value="${f.lineas}"/></td>
                    <td class="text-end">$<fmt:formatNumber value="${f.total}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
                    <td class="text-end">
                      <c:url var="urlVer" value="/inventario/facturas/ver"><c:param name="numero" value="${f.numeroFactura}"/></c:url>
                      <a href="${urlVer}" class="btn btn-sm btn-outline-accent">Ver</a>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
<script src="${pageContext.request.contextPath}/js/lectura-foto.js"></script>
