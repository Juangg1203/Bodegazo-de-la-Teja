<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-3">
      <div>
        <h1 class="fw-bold mb-1"><i class="bi bi-receipt-cutoff text-accent me-2"></i>Registrar factura de ingreso</h1>
        <p class="text-muted mb-0">Revisa los datos y las líneas. Al confirmar, cada producto suma su cantidad al stock.</p>
      </div>
      <a href="${pageContext.request.contextPath}/inventario/facturas" class="btn btn-outline-accent">
        <i class="bi bi-arrow-left me-1"></i> Facturas
      </a>
    </div>

    <c:if test="${not empty error}">
      <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/></div>
    </c:if>
    <c:if test="${not empty lectura.aviso}">
      <div class="alert alert-warning"><i class="bi bi-info-circle-fill me-2"></i><c:out value="${lectura.aviso}"/></div>
    </c:if>
        <c:if test="${not empty lectura.respuestaCruda and (not empty lectura.aviso or empty lectura.renglones)}">
          <details class="mb-3 small">
            <summary class="text-muted">Ver lo que respondió Google (para soporte)</summary>
            <pre class="bg-light border rounded p-2 mt-2" style="white-space:pre-wrap; max-height:300px; overflow:auto;"><c:out value="${lectura.respuestaCruda}"/></pre>
          </details>
        </c:if>
    <c:if test="${not empty fotoDataUrl and empty lectura.aviso and not empty lectura.renglones and empty error}">
      <div class="alert alert-success">
        <i class="bi bi-check-circle-fill me-2"></i>Se leyeron <strong>${lectura.renglones.size()}</strong> línea(s) de la factura.
        Compáralas con la foto; las marcadas en amarillo no se leyeron bien.
      </div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/inventario/facturas">
      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
      <input type="hidden" name="fotoDataUrl" value="${fotoDataUrl}" data-foto-reenvio/>
      <div class="row g-4">
        <c:if test="${not empty fotoDataUrl}">
          <div class="col-lg-3">
            <div class="card card-bodegazo p-2" style="position:sticky; top:90px;">
              <a href="${fotoDataUrl}" target="_blank" title="Ver en grande">
                <img src="${fotoDataUrl}" alt="Foto de la factura" class="img-fluid rounded">
              </a>
              <div class="small text-muted text-center mt-1">Toca la foto para verla en grande</div>
            </div>
          </div>
        </c:if>
        <div class="${not empty fotoDataUrl ? 'col-lg-9' : 'col-12'}">
          <div class="card card-bodegazo p-4 mb-3">
            <div class="row g-3">
              <div class="col-md-6">
                <label class="form-label fw-semibold">Proveedor</label>
                <select name="proveedorId" class="form-select" id="selProveedor">
                  <option value="">— Proveedor nuevo o sin proveedor —</option>
                  <c:forEach var="p" items="${proveedores}">
                    <option value="${p.id}" ${p.id == form.proveedorId ? 'selected' : ''}><c:out value="${p.nombreEmpresa}"/></option>
                  </c:forEach>
                </select>
                <input type="text" name="proveedorNuevo" class="form-control mt-2" id="txtProveedorNuevo"
                       placeholder="Nombre del proveedor nuevo" value="<c:out value='${form.proveedorNuevo}'/>">
              </div>
              <div class="col-md-3">
                <label class="form-label fw-semibold">N.º de factura</label>
                <input type="text" name="numeroFactura" class="form-control" maxlength="50" required value="<c:out value='${form.numeroFactura}'/>">
              </div>
              <div class="col-md-3">
                <label class="form-label fw-semibold">Fecha</label>
                <input type="date" name="fecha" class="form-control" value="${form.fecha}" required>
              </div>
              <div class="col-12">
                <div class="form-check">
                  <input class="form-check-input" type="checkbox" name="actualizarCosto" value="true" id="chkCosto" ${form.actualizarCosto ? 'checked' : ''}>
                  <input type="hidden" name="_actualizarCosto" value="on">
                  <label class="form-check-label small" for="chkCosto">Actualizar el costo de cada producto con el de esta factura</label>
                </div>
              </div>
            </div>
          </div>

          <div class="card card-bodegazo p-0 mb-3 overflow-hidden" data-revision data-modo="factura">
            <div class="table-responsive">
              <table class="table align-middle mb-0">
                <thead class="table-light">
                  <tr><th>En la factura</th><th>Producto</th><th>Cantidad</th><th>Costo unit.</th><th class="text-end">Subtotal</th><th></th></tr>
                </thead>
                <tbody></tbody>
                <tfoot>
                  <tr>
                    <td colspan="4">
                      <button type="button" class="btn btn-sm btn-outline-accent" data-agregar>
                        <i class="bi bi-plus-lg me-1"></i> Agregar línea
                      </button>
                    </td>
                    <td class="text-end fs-5 fw-bold" data-total>$0</td>
                    <td></td>
                  </tr>
                </tfoot>
              </table>
            </div>
          </div>
          <p class="small text-muted">Si un producto de la factura no existe en el catálogo, créalo primero en <a href="${pageContext.request.contextPath}/administracion/productos">Administrar productos</a> o quita esa línea.</p>

          <button type="submit" class="btn btn-accent w-100 py-3">
            <i class="bi bi-box-arrow-in-down me-1"></i> Confirmar y sumar al inventario
          </button>
        </div>
      </div>
    </form>

    <script type="application/json" id="catalogoJson">${catalogoJson}</script>
    <script type="application/json" id="lecturaJson">${lecturaJson}</script>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
<script src="${pageContext.request.contextPath}/js/lectura-foto.js"></script>
<script>
  (function () {
    var sel = document.getElementById('selProveedor');
    var txt = document.getElementById('txtProveedorNuevo');
    function sync() { txt.style.display = sel.value ? 'none' : ''; if (sel.value) txt.value = ''; }
    sel.addEventListener('change', sync); sync();
  })();
</script>
