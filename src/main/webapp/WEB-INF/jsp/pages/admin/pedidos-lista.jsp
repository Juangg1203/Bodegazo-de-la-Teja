<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container-fluid px-lg-5 py-5">
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4">
      <div>
        <span class="eyebrow">Tienda en línea</span>
        <h1 class="fw-bold mt-2 mb-0"><i class="bi bi-box2-heart-fill text-accent me-2"></i>Gestión de pedidos</h1>
      </div>
      <div class="d-flex gap-2 flex-wrap">
        <a href="${pageContext.request.contextPath}/administracion/rutas" class="btn btn-accent"><i class="bi bi-signpost-split-fill me-1"></i>Rutas de entrega</a>
        <a href="${pageContext.request.contextPath}/administracion/domicilios" class="btn btn-outline-accent"><i class="bi bi-sliders me-1"></i>Configurar domicilios</a>
      </div>
    </div>

    <div class="row g-3 mb-4">
      <div class="col-6 col-md"><a class="text-decoration-none" href="?estado=RECIBIDO"><div class="card card-bodegazo stat-card ${contadores.porCotizar > 0 ? 'stat-alerta' : ''}"><span class="stat-icono"><i class="bi bi-calculator"></i></span><div><div class="stat-valor">${contadores.porCotizar}</div><div class="stat-label">Domicilios por cotizar</div></div></div></a></div>
      <div class="col-6 col-md"><a class="text-decoration-none" href="?estado=PAGO_PENDIENTE"><div class="card card-bodegazo stat-card"><span class="stat-icono"><i class="bi bi-wallet2"></i></span><div><div class="stat-valor">${contadores.porPagar}</div><div class="stat-label">Esperando pago</div></div></div></a></div>
      <div class="col-6 col-md"><a class="text-decoration-none" href="?estadoPago=PAGADO"><div class="card card-bodegazo stat-card"><span class="stat-icono"><i class="bi bi-box-seam"></i></span><div><div class="stat-valor">${contadores.porPreparar}</div><div class="stat-label">Por preparar</div></div></div></a></div>
      <div class="col-6 col-md"><a class="text-decoration-none" href="?estado=PREPARADO"><div class="card card-bodegazo stat-card ${contadores.porDespachar > 0 ? 'stat-oscura' : ''}"><span class="stat-icono"><i class="bi bi-truck"></i></span><div><div class="stat-valor">${contadores.porDespachar}</div><div class="stat-label">Por despachar</div></div></div></a></div>
      <div class="col-12 col-md"><a class="text-decoration-none" href="?estado=EN_CAMINO"><div class="card card-bodegazo stat-card"><span class="stat-icono"><i class="bi bi-signpost-2"></i></span><div><div class="stat-valor">${contadores.enCamino}</div><div class="stat-label">En ruta</div></div></div></a></div>
    </div>

    <c:if test="${not empty mensaje}"><div class="alert alert-success"><c:out value="${mensaje}"/></div></c:if>

    <form class="card card-bodegazo p-3 mb-4 filtros-pedidos" method="get">
      <div class="row g-2 align-items-end">
        <div class="col-6 col-md-2"><label class="form-label small fw-semibold">Desde</label><input type="date" name="desde" value="${fDesde}" class="form-control"></div>
        <div class="col-6 col-md-2"><label class="form-label small fw-semibold">Hasta</label><input type="date" name="hasta" value="${fHasta}" class="form-control"></div>
        <div class="col-12 col-md-3"><label class="form-label small fw-semibold">Cliente o teléfono</label><input type="search" name="cliente" value="<c:out value='${fCliente}'/>" class="form-control" placeholder="Nombre o celular"></div>
        <div class="col-6 col-md-2"><label class="form-label small fw-semibold">Estado del pago</label>
          <select name="estadoPago" class="form-select"><option value="">Todos</option>
            <c:forEach var="e" items="${estadosPago}"><option value="${e}" ${fEstadoPago == e ? 'selected' : ''}><c:out value="${nombresEstadoPago[e]}"/></option></c:forEach>
          </select></div>
        <div class="col-6 col-md-2"><label class="form-label small fw-semibold">Estado del pedido / entrega</label>
          <select name="estado" class="form-select"><option value="">Todos</option>
            <c:forEach var="e" items="${estados}"><option value="${e}" ${fEstado == e ? 'selected' : ''}><c:out value="${nombresEstado[e]}"/></option></c:forEach>
          </select></div>
        <div class="col-12 col-md-1 d-grid"><button class="btn btn-accent"><i class="bi bi-funnel-fill"></i></button></div>
      </div>
      <c:if test="${not empty fDesde || not empty fHasta || not empty fCliente || not empty fEstadoPago || not empty fEstado}">
        <a href="${pageContext.request.contextPath}/administracion/pedidos" class="small mt-2">Quitar filtros</a>
      </c:if>
    </form>

    <div class="card card-bodegazo p-0 overflow-hidden">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0 tabla-pedidos">
          <thead class="table-light">
            <tr>
              <th>Pedido</th><th>Cliente</th><th>Teléfono</th><th>Fecha</th><th>Productos</th>
              <th class="text-end">Productos $</th><th>Dirección de entrega</th><th class="text-end">Domicilio</th>
              <th>Pago</th><th>Estado</th><th></th>
            </tr>
          </thead>
          <tbody>
            <c:forEach var="p" items="${pedidos}">
              <tr>
                <td class="fw-bold text-nowrap"><c:out value="${p.numero}"/></td>
                <td><c:out value="${p.direccion.nombreContacto}"/></td>
                <td class="text-nowrap"><c:out value="${p.direccion.celular}"/></td>
                <td class="text-nowrap small"><c:out value="${p.fechaTexto}"/></td>
                <td class="productos-lista">
                  <c:forEach var="d" items="${p.cotizacion.detalles}" varStatus="st"><fmt:formatNumber value="${d.cantidad}" maxFractionDigits="2"/> × <c:out value="${d.producto.nombre}"/><c:if test="${!st.last}"><br></c:if></c:forEach>
                </td>
                <td class="text-end text-nowrap"><fmt:formatNumber value="${p.subtotalProductos}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
                <td class="small" style="max-width: 220px;">
                  <c:choose><c:when test="${p.recogeEnBodega}"><i class="bi bi-shop me-1"></i>Recoge en bodega</c:when>
                    <c:otherwise><c:out value="${p.direccion.direccionCompleta}"/></c:otherwise></c:choose>
                </td>
                <td class="text-end text-nowrap">
                  <c:choose>
                    <c:when test="${p.estadoDomicilio == 'PENDIENTE_COTIZACION'}"><span class="badge-estado p-PENDIENTE">Cotizar</span></c:when>
                    <c:when test="${p.estadoDomicilio == 'COTIZADO'}"><fmt:formatNumber value="${p.costoDomicilio}" type="currency" currencySymbol="$" maxFractionDigits="0"/> <span class="small text-muted">(sin aceptar)</span></c:when>
                    <c:otherwise><fmt:formatNumber value="${p.costoDomicilio}" type="currency" currencySymbol="$" maxFractionDigits="0"/></c:otherwise>
                  </c:choose>
                </td>
                <td><span class="badge-estado p-${p.estadoPago}"><c:out value="${p.estadoPagoTexto}"/></span></td>
                <td><span class="badge-estado e-${p.estado}"><c:out value="${p.estadoTexto}"/></span></td>
                <td><a href="${pageContext.request.contextPath}/administracion/pedidos/${p.id}" class="btn btn-sm btn-outline-accent">Abrir</a></td>
              </tr>
            </c:forEach>
            <c:if test="${empty pedidos}">
              <tr><td colspan="11" class="text-center text-muted py-4">No hay pedidos con estos filtros.</td></tr>
            </c:if>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
