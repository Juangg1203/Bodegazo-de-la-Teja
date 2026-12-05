<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <div class="panel-bienvenida">
      <span class="eyebrow" style="color: var(--bz-sol);">Panel</span>
      <h1 class="fw-bold mt-2 mb-1">¡Bienvenido, <c:out value="${usuario.nombre}"/>!</h1>
      <p class="text-muted mb-0">Tus opciones principales están en el menú de arriba.</p>
    </div>

    <!-- ================= Tienda en línea (Administrador y Jefe de Bodega) ================= -->
    <c:if test="${not empty pedidosContadores}">
      <h5 class="titulo-seccion"><i class="bi bi-box2-heart-fill text-accent"></i>Tienda en línea</h5>
      <div class="row g-3 mb-4">
        <div class="col-6 col-md-3"><a class="text-decoration-none" href="${pageContext.request.contextPath}/administracion/pedidos"><div class="card card-bodegazo stat-card ${pedidosContadores.porCotizar > 0 ? 'stat-alerta' : ''}"><span class="stat-icono"><i class="bi bi-calculator"></i></span><div><div class="stat-valor">${pedidosContadores.porCotizar}</div><div class="stat-label">Domicilios por cotizar</div></div></div></a></div>
        <div class="col-6 col-md-3"><a class="text-decoration-none" href="${pageContext.request.contextPath}/administracion/pedidos?estado=PAGO_PENDIENTE"><div class="card card-bodegazo stat-card"><span class="stat-icono"><i class="bi bi-wallet2"></i></span><div><div class="stat-valor">${pedidosContadores.porPagar}</div><div class="stat-label">Esperando pago</div></div></div></a></div>
        <div class="col-6 col-md-3"><a class="text-decoration-none" href="${pageContext.request.contextPath}/administracion/pedidos"><div class="card card-bodegazo stat-card"><span class="stat-icono"><i class="bi bi-box-seam"></i></span><div><div class="stat-valor">${pedidosContadores.porPreparar}</div><div class="stat-label">Por preparar</div></div></div></a></div>
        <div class="col-6 col-md-3"><a class="text-decoration-none" href="${pageContext.request.contextPath}/administracion/rutas"><div class="card card-bodegazo stat-card ${pedidosContadores.porDespachar > 0 ? 'stat-oscura' : ''}"><span class="stat-icono"><i class="bi bi-truck"></i></span><div><div class="stat-valor">${pedidosContadores.porDespachar}</div><div class="stat-label">Por despachar</div></div></div></a></div>
      </div>
    </c:if>

    <!-- ================= ADMINISTRADOR: panel administrativo, estadísticas y control ================= -->
    <c:if test="${esAdmin}">
      <div class="alert alert-light border d-flex align-items-center mb-4">
        <i class="bi bi-shield-lock-fill text-accent fs-4 me-2"></i>
        <div>
          <strong>Panel de Administración</strong> — gestión, estadísticas y control del sistema.
          La venta, cotización y consulta del catálogo son funciones operativas de Empleados, Jefe de Bodega y Clientes.
        </div>
      </div>
      <h5 class="titulo-seccion"><i class="bi bi-graph-up-arrow text-accent"></i>Reportes generales</h5>
      <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
          <div class="card card-bodegazo stat-card">
            <span class="stat-icono"><i class="bi bi-grid-3x3-gap-fill"></i></span>
            <div>
              <div class="stat-valor"><c:out value="${totalProductos}"/></div>
              <div class="stat-label">Productos</div>
            </div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="card card-bodegazo stat-card">
            <span class="stat-icono"><i class="bi bi-people-fill"></i></span>
            <div>
              <div class="stat-valor"><c:out value="${totalUsuarios}"/></div>
              <div class="stat-label">Usuarios</div>
            </div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="card card-bodegazo stat-card">
            <span class="stat-icono"><i class="bi bi-person-vcard-fill"></i></span>
            <div>
              <div class="stat-valor"><c:out value="${totalClientes}"/></div>
              <div class="stat-label">Clientes</div>
            </div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="card card-bodegazo stat-card ${cantidadStockBajo > 0 ? 'stat-alerta' : 'stat-oscura'}">
            <span class="stat-icono"><i class="bi bi-exclamation-triangle-fill"></i></span>
            <div>
              <div class="stat-valor"><c:out value="${cantidadStockBajo}"/></div>
              <div class="stat-label">Productos con stock bajo</div>
            </div>
          </div>
        </div>
      </div>
      <h5 id="graficosAdmin" class="titulo-seccion mt-5"><i class="bi bi-bar-chart-line-fill text-accent"></i>Gráficos</h5>
      <div class="row g-3 mb-4">
        <div class="col-lg-6">
          <div class="card card-bodegazo p-3">
            <h6 class="fw-bold mb-3">Ventas de los últimos 7 días</h6>
            <canvas id="graficoVentas" height="220"></canvas>
          </div>
        </div>
        <div class="col-lg-6">
          <div class="card card-bodegazo p-3">
            <h6 class="fw-bold mb-3">Productos activos por categoría</h6>
            <canvas id="graficoCategorias" height="220"></canvas>
          </div>
        </div>
        <div class="col-12">
          <div class="card card-bodegazo p-3">
            <h6 class="fw-bold mb-3">Top 5 productos más vendidos</h6>
            <canvas id="graficoTop" height="140"></canvas>
          </div>
        </div>
      </div>

      <script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.4/chart.umd.min.js"></script>
      <script>
        document.addEventListener('DOMContentLoaded', function () {
          const colorAccent = '#b8341c';
          const colorAzul = '#33271f';
          const paletaCategorias = ['#b8341c', '#33271f', '#ee7a35', '#8a7d74', '#ffb547'];
          // Tipografía y estilo de marca para todos los gráficos
          Chart.defaults.font.family = "'Manrope', system-ui, sans-serif";
          Chart.defaults.color = '#6e625a';
          Chart.defaults.borderColor = '#ece3db';
          Chart.defaults.plugins.tooltip.backgroundColor = '#231a15';
          Chart.defaults.plugins.tooltip.padding = 10;
          Chart.defaults.plugins.tooltip.cornerRadius = 10;

          // Ventas últimos 7 días (línea)
          new Chart(document.getElementById('graficoVentas'), {
            type: 'line',
            data: {
              labels: [<c:forEach var="e" items="${etiquetasVentas}" varStatus="s">'<c:out value="${e}"/>'<c:if test="${!s.last}">,</c:if></c:forEach>],
              datasets: [{
                label: 'Ventas ($)',
                data: [<c:forEach var="v" items="${valoresVentas}" varStatus="s">${v}<c:if test="${!s.last}">,</c:if></c:forEach>],
                borderColor: colorAccent,
                backgroundColor: 'rgba(184,52,28,0.12)',
                tension: 0.35,
                fill: true,
                borderWidth: 3,
                pointRadius: 4,
                pointHoverRadius: 7,
                pointBackgroundColor: colorAccent
              }]
            },
            options: { plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true } } }
          });

          // Productos por categoría (dona)
          new Chart(document.getElementById('graficoCategorias'), {
            type: 'doughnut',
            data: {
              labels: [<c:forEach var="e" items="${etiquetasCategorias}" varStatus="s">'<c:out value="${e}"/>'<c:if test="${!s.last}">,</c:if></c:forEach>],
              datasets: [{
                data: [<c:forEach var="v" items="${valoresCategorias}" varStatus="s">${v}<c:if test="${!s.last}">,</c:if></c:forEach>],
                backgroundColor: paletaCategorias,
                borderWidth: 3,
                borderColor: '#fff',
                hoverOffset: 8
              }]
            },
            options: { plugins: { legend: { position: 'bottom' } } }
          });

          // Top productos más vendidos (barras horizontales)
          new Chart(document.getElementById('graficoTop'), {
            type: 'bar',
            data: {
              labels: [<c:forEach var="e" items="${etiquetasTop}" varStatus="s">'<c:out value="${e}"/>'<c:if test="${!s.last}">,</c:if></c:forEach>],
              datasets: [{
                label: 'Unidades vendidas',
                data: [<c:forEach var="v" items="${valoresTop}" varStatus="s">${v}<c:if test="${!s.last}">,</c:if></c:forEach>],
                backgroundColor: colorAzul,
                borderRadius: 8,
                hoverBackgroundColor: colorAccent
              }]
            },
            options: { indexAxis: 'y', plugins: { legend: { display: false } }, scales: { x: { beginAtZero: true } } }
          });
        });
      </script>
    </c:if>

    <!-- ================= JEFE DE BODEGA: alerta de inventario ================= -->
    <c:if test="${esJefeBodega}">
      <h5 class="titulo-seccion"><i class="bi bi-box-seam-fill text-accent"></i>Estado del inventario</h5>
      <c:choose>
        <c:when test="${cantidadStockBajo > 0}">
          <div class="alert alert-warning shadow-sm">
            <i class="bi bi-exclamation-triangle-fill me-2"></i>
            Tienes <strong><c:out value="${cantidadStockBajo}"/></strong> producto(s) con stock igual o por debajo del mínimo.
          </div>
          <div class="card card-bodegazo p-3 mb-4">
            <table class="table table-sm mb-0">
              <thead>
                <tr><th>Producto</th><th class="text-end">Stock actual</th><th class="text-end">Stock mínimo</th></tr>
              </thead>
              <tbody>
                <c:forEach var="item" items="${stockBajo}">
                  <tr>
                    <td><c:out value="${item.producto.nombre}"/></td>
                    <td class="text-end text-danger fw-bold"><c:out value="${item.stockActual}"/></td>
                    <td class="text-end"><c:out value="${item.stockMinimo}"/></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:when>
        <c:otherwise>
          <div class="alert alert-success shadow-sm mb-4">
            <i class="bi bi-check-circle-fill me-2"></i>Todo el inventario está por encima del stock mínimo.
          </div>
        </c:otherwise>
      </c:choose>

      <c:if test="${not empty movimientosRecientes}">
        <h6 class="fw-bold mb-2">Movimientos recientes de inventario</h6>
        <div class="card card-bodegazo p-0 overflow-hidden mb-4">
          <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
              <tr><th>Producto</th><th>Tipo</th><th class="text-end">Cantidad</th><th>Fecha</th></tr>
            </thead>
            <tbody>
              <c:forEach var="m" items="${movimientosRecientes}">
                <tr>
                  <td><c:out value="${m.producto.nombre}"/></td>
                  <td>
                    <c:choose>
                      <c:when test="${m.tipoMovimiento == 'ENTRADA'}"><span class="badge bg-success">Entrada</span></c:when>
                      <c:when test="${m.tipoMovimiento == 'SALIDA'}"><span class="badge bg-danger">Salida</span></c:when>
                      <c:when test="${m.tipoMovimiento == 'VENTA'}"><span class="badge bg-primary">Venta</span></c:when>
                      <c:otherwise><span class="badge bg-secondary"><c:out value="${m.tipoMovimiento}"/></span></c:otherwise>
                    </c:choose>
                  </td>
                  <td class="text-end"><c:out value="${m.cantidad}"/></td>
                  <td><c:out value="${m.fechaFormateada}"/></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:if>

    </c:if>

    <!-- ================= EMPLEADO: mis ventas de hoy + cotizaciones pendientes ================= -->
    <c:if test="${esEmpleado}">
      <div class="row g-3 mb-4">
        <div class="col-md-6">
          <div class="card card-bodegazo stat-card">
            <span class="stat-icono"><i class="bi bi-receipt"></i></span>
            <div>
              <div class="stat-label mt-0 mb-1">Mis ventas de hoy</div>
              <div class="stat-valor"><c:out value="${ventasHoyCantidad}"/></div>
              <div class="stat-label">$<fmt:formatNumber value="${ventasHoyTotal}" type="number" groupingUsed="true" maxFractionDigits="0"/></div>
            </div>
          </div>
        </div>
        <div class="col-md-6">
          <div class="card card-bodegazo stat-card">
            <span class="stat-icono"><i class="bi bi-file-earmark-text-fill"></i></span>
            <div>
              <div class="stat-label mt-0 mb-1">Cotizaciones pendientes por atender</div>
              <div class="stat-valor"><c:out value="${cotizacionesPendientes.size()}"/></div>
              <a href="${pageContext.request.contextPath}/cotizaciones" class="small">Ver todas <i class="bi bi-arrow-right"></i></a>
            </div>
          </div>
        </div>
      </div>

      <c:if test="${not empty cotizacionesPendientes}">
        <h6 class="fw-bold mb-2">Últimas cotizaciones pendientes</h6>
        <div class="card card-bodegazo p-0 overflow-hidden mb-4">
          <table class="table table-hover align-middle mb-0">
            <tbody>
              <c:forEach var="cot" items="${cotizacionesPendientes}">
                <tr>
                  <td>#<c:out value="${cot.id}"/></td>
                  <td><c:out value="${cot.clienteNombre}"/></td>
                  <td class="text-end">$<fmt:formatNumber value="${cot.total}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
                  <td class="text-end">
                    <a href="${pageContext.request.contextPath}/cotizaciones/${cot.id}" class="btn btn-sm btn-outline-accent">Ver</a>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:if>

    </c:if>

    <!-- ================= CLIENTE: mis cotizaciones y compras ================= -->
    <c:if test="${esCliente}">
      <a href="${pageContext.request.contextPath}/pedidos" class="btn btn-accent mb-4"><i class="bi bi-bag-check-fill me-1"></i>Ver mis pedidos y su seguimiento</a>
      <c:choose>
        <c:when test="${not empty misCotizaciones || not empty misCompras}">
          <div class="row g-3 mb-4">
            <div class="col-md-4">
              <div class="card card-bodegazo stat-card stat-oscura">
                <span class="stat-icono"><i class="bi bi-wallet2"></i></span>
                <div>
                  <div class="stat-label mt-0 mb-1">Total gastado</div>
                  <div class="stat-valor">$<fmt:formatNumber value="${totalGastado}" type="number" groupingUsed="true" maxFractionDigits="0"/></div>
                </div>
              </div>
            </div>
          </div>

          <c:if test="${not empty misCotizaciones}">
            <h6 class="fw-bold mb-2">Mis cotizaciones recientes</h6>
            <div class="card card-bodegazo p-0 overflow-hidden mb-4">
              <table class="table table-hover align-middle mb-0">
                <tbody>
                  <c:forEach var="cot" items="${misCotizaciones}">
                    <tr>
                      <td>#<c:out value="${cot.id}"/></td>
                      <td><span class="badge bg-secondary"><c:out value="${cot.estado}"/></span></td>
                      <td class="text-end">$<fmt:formatNumber value="${cot.total}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
                      <td class="text-end">
                        <a href="${pageContext.request.contextPath}/cotizaciones/${cot.id}" class="btn btn-sm btn-outline-accent">Ver</a>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:if>

          <c:if test="${not empty misCompras}">
            <h6 class="fw-bold mb-2">Mis compras recientes</h6>
            <div class="card card-bodegazo p-0 overflow-hidden mb-4">
              <table class="table table-hover align-middle mb-0">
                <tbody>
                  <c:forEach var="v" items="${misCompras}">
                    <tr>
                      <td>#<c:out value="${v.id}"/></td>
                      <td><c:out value="${v.metodoPago}"/></td>
                      <td class="text-end">$<fmt:formatNumber value="${v.total}" type="number" groupingUsed="true" maxFractionDigits="0"/></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:if>
        </c:when>
        <c:otherwise>
          <div class="alert alert-light border">
            <i class="bi bi-info-circle text-accent me-2"></i>
            Todavía no tienes cotizaciones ni compras — cuando hagas tu primera cotización, la vas a ver aquí.
          </div>
        </c:otherwise>
      </c:choose>

    </c:if>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
