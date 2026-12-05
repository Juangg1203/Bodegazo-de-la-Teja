<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-4">
      <div>
        <span class="eyebrow">Despachos</span>
        <h1 class="fw-bold mt-2 mb-0"><i class="bi bi-signpost-split-fill text-accent me-2"></i>Rutas de entrega</h1>
      </div>
      <a href="${pageContext.request.contextPath}/administracion/pedidos" class="btn btn-outline-accent"><i class="bi bi-box2-heart me-1"></i>Gestión de pedidos</a>
    </div>

    <c:if test="${not empty mensaje}"><div class="alert alert-success"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>

    <div class="card card-bodegazo p-4 mb-5">
      <h5 class="fw-bold mb-1">Pedidos pendientes de despacho</h5>
      <p class="small text-muted mb-3">Marca los pedidos que salen juntos, elige conductor y vehículo y crea la ruta. El orden de entrega se puede ajustar después.</p>
      <c:choose>
        <c:when test="${empty pendientes}">
          <p class="text-muted mb-0">No hay pedidos preparados para despacho. Un pedido aparece aquí cuando está pagado (o con contra entrega autorizada) y marcado como "Preparado para despacho".</p>
        </c:when>
        <c:otherwise>
          <form action="${pageContext.request.contextPath}/administracion/rutas" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <div class="table-responsive mb-3">
              <table class="table align-middle mb-0">
                <thead class="table-light"><tr><th></th><th>Pedido</th><th>Cliente</th><th>Dirección</th><th class="text-end">Peso</th><th>Pago</th></tr></thead>
                <tbody>
                  <c:forEach var="p" items="${pendientes}">
                    <tr>
                      <td><input class="form-check-input" type="checkbox" name="pedidoIds" value="${p.id}" id="pd${p.id}"></td>
                      <td><label for="pd${p.id}" class="fw-bold"><c:out value="${p.numero}"/></label></td>
                      <td><c:out value="${p.direccion.nombreContacto}"/><div class="small text-muted"><c:out value="${p.direccion.celular}"/></div></td>
                      <td class="small"><c:out value="${p.direccion.direccionCompleta}"/></td>
                      <td class="text-end small"><c:if test="${not empty p.pesoTotalKg}"><fmt:formatNumber value="${p.pesoTotalKg}" maxFractionDigits="0"/> kg</c:if></td>
                      <td><span class="badge-estado p-${p.estadoPago}"><c:out value="${p.estadoPagoTexto}"/></span></td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
            <div class="row g-2 align-items-end">
              <div class="col-md-3"><label class="form-label small fw-semibold">Fecha de salida</label><input type="date" name="fecha" value="${hoy}" class="form-control"></div>
              <div class="col-md-3"><label class="form-label small fw-semibold">Conductor</label>
                <select name="conductorId" class="form-select" required><option value="">Elige...</option>
                  <c:forEach var="c" items="${conductores}"><option value="${c.id}"><c:out value="${c.nombre}"/></option></c:forEach></select></div>
              <div class="col-md-3"><label class="form-label small fw-semibold">Vehículo</label>
                <select name="vehiculoId" class="form-select" required><option value="">Elige...</option>
                  <c:forEach var="v" items="${vehiculos}"><option value="${v.id}"><c:out value="${v.etiqueta}"/> · <fmt:formatNumber value="${v.capacidadKg}" maxFractionDigits="0"/> kg${v.disponible ? '' : ' (no disponible)'}</option></c:forEach></select></div>
              <div class="col-md-3 d-grid"><button class="btn btn-accent"><i class="bi bi-plus-circle me-1"></i>Crear ruta</button></div>
              <div class="col-12"><input type="text" name="notas" class="form-control" maxlength="500" placeholder="Notas de la ruta (opcional)"></div>
            </div>
            <c:if test="${empty conductores || empty vehiculos}">
              <p class="small text-danger mt-2 mb-0">Primero registra conductores y vehículos en <a href="${pageContext.request.contextPath}/administracion/domicilios#vehiculos">Configurar domicilios</a>.</p>
            </c:if>
          </form>
        </c:otherwise>
      </c:choose>
    </div>

    <h5 class="titulo-seccion"><i class="bi bi-list-ol text-accent"></i>Rutas</h5>
    <div class="card card-bodegazo p-0 overflow-hidden">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="table-light"><tr><th>Ruta</th><th>Salida</th><th>Conductor</th><th>Vehículo</th><th>Pedidos</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            <c:forEach var="r" items="${rutas}">
              <tr>
                <td class="fw-bold"><c:out value="${r.numero}"/></td>
                <td><c:out value="${r.fechaSalida}"/></td>
                <td><c:out value="${r.conductor.nombre}"/></td>
                <td><c:out value="${r.vehiculo.etiqueta}"/></td>
                <td class="small"><c:forEach var="e" items="${r.entregas}" varStatus="st"><c:out value="${e.pedido.numero}"/> (<c:out value="${e.estadoTexto}"/>)<c:if test="${!st.last}"><br></c:if></c:forEach></td>
                <td><c:out value="${r.estadoTexto}"/></td>
                <td><a class="btn btn-sm btn-outline-accent" href="${pageContext.request.contextPath}/administracion/rutas/${r.id}">Abrir</a></td>
              </tr>
            </c:forEach>
            <c:if test="${empty rutas}"><tr><td colspan="7" class="text-center text-muted py-4">Aún no hay rutas.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
