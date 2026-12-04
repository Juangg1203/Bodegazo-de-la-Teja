<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-3">
      <div>
        <h1 class="fw-bold mb-1"><i class="bi bi-journal-text text-accent me-2"></i>Ventas del cuaderno</h1>
        <p class="text-muted mb-0">Toma una foto de la página del día: el sistema la lee, tú revisas y al confirmar se registran las ventas y baja el stock.</p>
      </div>
      <a href="${pageContext.request.contextPath}/ventas" class="btn btn-outline-accent">
        <i class="bi bi-arrow-left me-1"></i> Historial de ventas
      </a>
    </div>

    <c:if test="${not empty resultadoConexion}">
      <div class="alert ${resultadoConexion.startsWith('OK') ? 'alert-success' : 'alert-danger'}">
        <i class="bi bi-wifi me-2"></i><strong>Prueba de conexión:</strong> <c:out value="${resultadoConexion}"/>
      </div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/></div>
    </c:if>

    <c:choose>
      <%-- ============ PASO 1: subir la foto ============ --%>
      <c:when test="${not revisando}">
        <div class="row g-4">
          <div class="col-lg-7">
            <form class="card card-bodegazo p-4" method="post" enctype="multipart/form-data" data-subir-foto
                  action="${pageContext.request.contextPath}/ventas/cuaderno/leer?${_csrf.parameterName}=${_csrf.token}">
              <h5 class="fw-bold mb-3"><span class="badge bg-dark me-2">1</span>Foto de la página del cuaderno</h5>
              <label class="d-block border border-2 rounded-3 p-4 text-center" style="border-style:dashed !important; cursor:pointer;">
                <i class="bi bi-camera-fill fs-1 text-accent d-block mb-2"></i>
                <span class="fw-semibold">Toca aquí para tomar la foto o elegirla</span>
                <span class="d-block small text-muted">Desde el celular abre la cámara directamente</span>
                <input type="file" name="foto" accept="image/*" capture="environment" class="d-none" required>
              </label>
              <div class="text-center my-3" data-vista-previa></div>
              <button type="submit" class="btn btn-accent w-100 py-3" disabled>
                <i class="bi bi-magic me-1"></i> Leer la foto
              </button>
              <c:if test="${not lecturaDisponible}">
                <div class="alert alert-warning small mt-3 mb-0">
                  <i class="bi bi-info-circle me-1"></i>
                  La lectura automática aún no está activada. Puedes subir la foto igual: aparecerá al lado para que escribas los renglones mirándola.
                </div>
              </c:if>
            </form>
          </div>
          <div class="col-lg-5">
            <div class="card card-bodegazo p-4 h-100">
              <h6 class="fw-bold"><i class="bi bi-lightbulb text-accent me-1"></i>Para que se lea bien</h6>
              <ul class="small text-muted mb-4">
                <li>Una página por foto, derecha y con buena luz (sin sombra del celular).</li>
                <li>Que se vea la fecha arriba de la página si la anotan.</li>
                <li>Siempre podrás corregir todo antes de guardar.</li>
              </ul>
              <a href="${pageContext.request.contextPath}/ventas/cuaderno?manual=1" class="btn btn-outline-accent">
                <i class="bi bi-pencil-square me-1"></i> Escribirlas sin foto
              </a>
              <a href="${pageContext.request.contextPath}/ventas/cuaderno/probar-conexion" class="btn btn-link btn-sm mt-2"
                 onclick="this.innerHTML='Probando… (hasta 2 minutos)'">
                <i class="bi bi-wifi me-1"></i> Probar conexión con Google
              </a>
            </div>
          </div>
        </div>
      </c:when>

      <%-- ============ PASO 2: revisar y confirmar ============ --%>
      <c:otherwise>
        <c:if test="${not empty lectura.aviso}">
          <div class="alert alert-warning"><i class="bi bi-info-circle-fill me-2"></i><c:out value="${lectura.aviso}"/></div>
        </c:if>
        <c:if test="${not empty lectura.respuestaCruda and (not empty lectura.aviso or empty lectura.renglones)}">
          <details class="mb-3 small">
            <summary class="text-muted">Ver lo que respondió Google (para soporte)</summary>
            <pre class="bg-light border rounded p-2 mt-2" style="white-space:pre-wrap; max-height:300px; overflow:auto;"><c:out value="${lectura.respuestaCruda}"/></pre>
          </details>
        </c:if>
        <c:if test="${empty lectura.aviso and not empty lectura.renglones and empty error}">
          <div class="alert alert-success">
            <i class="bi bi-check-circle-fill me-2"></i>Se leyeron <strong>${lectura.renglones.size()}</strong> renglón(es).
            Compáralos con la foto; los marcados en amarillo no se leyeron bien.
          </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/ventas/cuaderno">
          <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
          <input type="hidden" name="fotoDataUrl" value="${fotoDataUrl}" data-foto-reenvio/>
          <div class="row g-4">
            <c:if test="${not empty fotoDataUrl}">
              <div class="col-lg-3">
                <div class="card card-bodegazo p-2" style="position:sticky; top:90px;">
                  <a href="${fotoDataUrl}" target="_blank" title="Ver en grande">
                    <img src="${fotoDataUrl}" alt="Foto del cuaderno" class="img-fluid rounded">
                  </a>
                  <div class="small text-muted text-center mt-1">Toca la foto para verla en grande</div>
                </div>
              </div>
            </c:if>
            <div class="${not empty fotoDataUrl ? 'col-lg-9' : 'col-12'}">
              <div class="card card-bodegazo p-4 mb-3">
                <div class="row g-3 align-items-end">
                  <div class="col-md-6">
                    <label class="form-label fw-semibold">Día de las ventas</label>
                    <input type="date" name="fecha" class="form-control" value="${fecha}" required>
                  </div>
                  <div class="col-md-6 small text-muted">
                    La forma de pago va por renglón (Nequi, Daviplata…). Se guarda una venta por cada forma de pago.
                  </div>
                </div>
              </div>

              <div class="card card-bodegazo p-0 mb-3 overflow-hidden" data-revision data-modo="venta">
                <div class="table-responsive">
                  <table class="table align-middle mb-0">
                    <thead class="table-light">
                      <tr><th>Escrito</th><th>Producto</th><th>Cantidad</th><th>Precio unit.</th><th>Pago</th><th class="text-end">Subtotal</th><th></th></tr>
                    </thead>
                    <tbody></tbody>
                    <tfoot>
                      <tr>
                        <td colspan="5">
                          <button type="button" class="btn btn-sm btn-outline-accent" data-agregar>
                            <i class="bi bi-plus-lg me-1"></i> Agregar renglón
                          </button>
                        </td>
                        <td class="text-end fs-5 fw-bold" data-total>$0</td>
                        <td></td>
                      </tr>
                    </tfoot>
                  </table>
                </div>
              </div>

              <button type="submit" class="btn btn-accent w-100 py-3">
                <i class="bi bi-check-circle-fill me-1"></i> Confirmar y descontar del inventario
              </button>
              <p class="small text-muted mt-2 mb-0">Se guarda a nombre de "Cliente Mostrador", una venta por cada forma de pago. Revisa bien antes de confirmar: cada página se carga una sola vez.</p>
            </div>
          </div>
        </form>

        <script type="application/json" id="catalogoJson">${catalogoJson}</script>
        <script type="application/json" id="lecturaJson">${lecturaJson}</script>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
<script src="${pageContext.request.contextPath}/js/lectura-foto.js"></script>
