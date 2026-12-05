<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <a href="${pageContext.request.contextPath}/administracion/rutas" class="small"><i class="bi bi-arrow-left me-1"></i>Rutas de entrega</a>
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mt-2 mb-4">
      <div>
        <h1 class="fw-bold mb-1"><c:out value="${ruta.numero}"/> <span class="fs-6 badge-estado e-${ruta.estado == 'EN_CAMINO' ? 'EN_CAMINO' : (ruta.estado == 'FINALIZADA' ? 'ENTREGADO' : (ruta.estado == 'CANCELADA' ? 'CANCELADO' : 'PREPARADO'))}"><c:out value="${ruta.estadoTexto}"/></span></h1>
        <div class="text-muted">Salida: <c:out value="${ruta.fechaSalida}"/> · Conductor: <strong><c:out value="${ruta.conductor.nombre}"/></strong><c:if test="${not empty ruta.conductor.telefono}"> (<c:out value="${ruta.conductor.telefono}"/>)</c:if> · Vehículo: <strong><c:out value="${ruta.vehiculo.etiqueta}"/></strong></div>
        <c:if test="${not empty ruta.notas}"><div class="small mt-1"><c:out value="${ruta.notas}"/></div></c:if>
      </div>
      <div class="d-flex gap-2">
        <c:if test="${ruta.estado == 'PLANEADA'}">
          <form action="${pageContext.request.contextPath}/administracion/rutas/${ruta.id}/iniciar" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button class="btn btn-accent" onclick="return confirm('¿La ruta sale ya de la bodega? Los clientes verán su pedido En camino.');"><i class="bi bi-truck me-1"></i>Salió de la bodega</button>
          </form>
          <form action="${pageContext.request.contextPath}/administracion/rutas/${ruta.id}/cancelar" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button class="btn btn-outline-danger" onclick="return confirm('¿Cancelar la ruta? Los pedidos vuelven a pendientes de despacho.');">Cancelar ruta</button>
          </form>
        </c:if>
      </div>
    </div>

    <c:if test="${not empty mensaje}"><div class="alert alert-success"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>

    <div class="card card-bodegazo p-0 overflow-hidden">
      <div class="table-responsive">
        <table class="table align-middle mb-0">
          <thead class="table-light"><tr><th>#</th><th>Pedido</th><th>Cliente</th><th>Dirección</th><th>Cobro</th><th>Estado</th><th>Acciones</th></tr></thead>
          <tbody>
            <c:forEach var="e" items="${ruta.entregas}" varStatus="st">
              <tr>
                <td class="text-nowrap">
                  <span class="fw-bold"><c:out value="${e.orden}"/></span>
                  <c:if test="${ruta.estado == 'PLANEADA' || ruta.estado == 'EN_CAMINO'}">
                    <form action="${pageContext.request.contextPath}/administracion/rutas/${ruta.id}/mover/${e.id}" method="post" class="d-inline">
                      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                      <button class="btn btn-sm btn-link p-0" name="arriba" value="true" ${st.first ? 'disabled' : ''} aria-label="Subir"><i class="bi bi-arrow-up"></i></button>
                      <button class="btn btn-sm btn-link p-0" name="arriba" value="false" ${st.last ? 'disabled' : ''} aria-label="Bajar"><i class="bi bi-arrow-down"></i></button>
                    </form>
                  </c:if>
                </td>
                <td><a href="${pageContext.request.contextPath}/administracion/pedidos/${e.pedido.id}" class="fw-bold"><c:out value="${e.pedido.numero}"/></a></td>
                <td><c:out value="${e.pedido.direccion.nombreContacto}"/><div class="small"><a href="tel:${e.pedido.direccion.celular}"><c:out value="${e.pedido.direccion.celular}"/></a></div></td>
                <td class="small" style="max-width: 280px;">
                  <c:out value="${e.pedido.direccion.direccionCompleta}"/>
                  <c:if test="${not empty e.pedido.direccion.indicaciones}"><div class="text-muted"><c:out value="${e.pedido.direccion.indicaciones}"/></div></c:if>
                  <c:if test="${e.pedido.direccion.tieneUbicacion}"><a target="_blank" rel="noopener" href="https://www.openstreetmap.org/?mlat=${e.pedido.direccion.latitud}&mlon=${e.pedido.direccion.longitud}#map=18/${e.pedido.direccion.latitud}/${e.pedido.direccion.longitud}"><i class="bi bi-map me-1"></i>Mapa</a></c:if>
                </td>
                <td class="small">
                  <c:choose>
                    <c:when test="${e.pedido.estadoPago == 'CONTRA_ENTREGA'}"><strong>Cobrar <fmt:formatNumber value="${e.pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></strong></c:when>
                    <c:otherwise>Pagado</c:otherwise>
                  </c:choose>
                </td>
                <td><c:out value="${e.estadoTexto}"/><c:if test="${not empty e.nota}"><div class="small text-muted"><c:out value="${e.nota}"/></div></c:if></td>
                <td>
                  <c:if test="${e.estado == 'EN_CAMINO'}">
                    <form action="${pageContext.request.contextPath}/administracion/rutas/${ruta.id}/entrega/${e.id}" method="post" class="d-flex gap-1 flex-wrap">
                      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                      <input type="text" name="nota" class="form-control form-control-sm" maxlength="300" placeholder="Nota (opcional)" style="max-width: 160px;">
                      <button class="btn btn-sm btn-success" name="entregada" value="true"><i class="bi bi-check-lg"></i> Entregado</button>
                      <button class="btn btn-sm btn-outline-danger" name="entregada" value="false">No se pudo</button>
                    </form>
                  </c:if>
                  <c:if test="${ruta.estado == 'PLANEADA'}">
                    <form action="${pageContext.request.contextPath}/administracion/rutas/${ruta.id}/quitar/${e.id}" method="post">
                      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                      <button class="btn btn-sm btn-outline-secondary">Quitar</button>
                    </form>
                  </c:if>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
    <p class="small text-muted mt-3"><i class="bi bi-info-circle me-1"></i>El cliente ve en "Mis pedidos" cada cambio de estado. La ubicación del vehículo en tiempo real no está disponible porque no hay un GPS conectado.</p>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
