<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<link rel="stylesheet" href="${pageContext.request.contextPath}/vendor/leaflet/leaflet.css">
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="csrf"><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/></c:set>

<main>
  <div class="container py-5">
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mb-3">
      <div>
        <span class="eyebrow">Tienda en línea</span>
        <h1 class="fw-bold mt-2 mb-0"><i class="bi bi-sliders text-accent me-2"></i>Configurar domicilios</h1>
      </div>
      <a href="${ctx}/administracion/pedidos" class="btn btn-outline-accent"><i class="bi bi-box2-heart me-1"></i>Gestión de pedidos</a>
    </div>

    <c:if test="${not empty mensaje}"><div class="alert alert-success"><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>

    <div class="card card-bodegazo p-4 mb-4">
      <h6 class="fw-bold mb-2">Para que el domicilio se calcule solo hace falta:</h6>
      <ul class="list-unstyled mb-2 small">
        <li><i class="bi ${hayZona ? 'bi-check-circle-fill text-success' : 'bi-x-circle-fill text-danger'} me-1"></i>Al menos una zona con tarifa (<a href="#zonas">Zonas</a>)</li>
        <li><i class="bi ${hayVehiculo ? 'bi-check-circle-fill text-success' : 'bi-x-circle-fill text-danger'} me-1"></i>Al menos un vehículo disponible (<a href="#vehiculos">Vehículos</a>)</li>
        <li><i class="bi ${productosSinPeso == 0 ? 'bi-check-circle-fill text-success' : 'bi-x-circle-fill text-danger'} me-1"></i>Peso de los productos<c:if test="${productosSinPeso > 0}">: faltan <c:out value="${productosSinPeso}"/> (pon un peso por tipo o uno por producto en <a href="#pesos">Pesos</a>)</c:if></li>
        <li><i class="bi ${bodegaConfirmada ? 'bi-check-circle-fill text-success' : 'bi-exclamation-circle-fill text-warning'} me-1"></i>Ubicación de la bodega confirmada en el mapa (solo para cobrar por km)</li>
      </ul>
      <p class="small text-muted mb-0">Mientras falte algo, los pedidos a domicilio llegan como <strong>"pendiente de cotización"</strong> y tú les pones el valor. Nunca se cobra un valor inventado.</p>
    </div>

    <%-- ================= Reglas generales ================= --%>
    <div class="card card-bodegazo p-4 mb-4" id="cuentas">
      <h5 class="fw-bold mb-1"><i class="bi bi-bank text-accent me-2"></i>Cuentas para pagar (compras por WhatsApp)</h5>
      <p class="small text-muted mb-3">Lo que escribas aquí lo ve el cliente al comprar por WhatsApp y sale en la remisión. Una cuenta por casilla, por ejemplo: <em>Nequi 300 000 0000 a nombre de …</em> o <em>Bancolombia ahorros 000-000000-00 a nombre de …</em>. Deja vacías las que no uses.</p>
      <form action="${pageContext.request.contextPath}/administracion/domicilios/cuentas" method="post">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        <div class="row g-2">
          <c:forEach var="cta" items="${cuentasPago}" varStatus="st">
            <div class="col-md-6"><input type="text" name="cuenta" class="form-control" maxlength="250" value="<c:out value='${cta}'/>" placeholder="Cuenta ${st.index + 1}"></div>
          </c:forEach>
        </div>
        <button class="btn btn-accent mt-3"><i class="bi bi-save me-1"></i>Guardar cuentas</button>
      </form>
    </div>

    <div class="card card-bodegazo p-4 mb-4" id="general">
      <h5 class="fw-bold mb-3"><i class="bi bi-gear-fill text-accent me-2"></i>Reglas generales</h5>
      <form action="${ctx}/administracion/domicilios/general" method="post">
        ${csrf}
        <div class="form-check form-switch mb-3">
          <input class="form-check-input" type="checkbox" id="activo" name="DOMICILIO_ACTIVO" ${cfg.DOMICILIO_ACTIVO == 'true' ? 'checked' : ''}>
          <label class="form-check-label fw-semibold" for="activo">Calcular domicilios automáticamente (si lo apagas, todos se cotizan a mano)</label>
        </div>
        <div class="row g-3">
          <div class="col-6 col-md-3"><label class="form-label small fw-semibold">Costo mínimo ($)</label><input name="DOMICILIO_COSTO_MINIMO" value="${cfg.DOMICILIO_COSTO_MINIMO}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-3"><label class="form-label small fw-semibold">Recargo por kg ($)</label><input name="DOMICILIO_COSTO_POR_KG" value="${cfg.DOMICILIO_COSTO_POR_KG}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-3"><label class="form-label small fw-semibold">Redondear a múltiplos de ($)</label><input name="DOMICILIO_REDONDEO" value="${cfg.DOMICILIO_REDONDEO}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-3"><label class="form-label small fw-semibold">Factor calles vs línea recta</label><input name="DOMICILIO_FACTOR_RUTA" value="${cfg.DOMICILIO_FACTOR_RUTA}" class="form-control" inputmode="decimal"><div class="form-text">1,35 = las calles suman 35 % más que la línea recta.</div></div>
        </div>
        <h6 class="fw-bold mt-4 mb-1">Pedidos voluminosos (se cotizan a mano si superan):</h6>
        <div class="row g-3">
          <div class="col-4"><label class="form-label small fw-semibold">Peso (kg)</label><input name="DOMICILIO_MAX_PESO_KG" value="${cfg.DOMICILIO_MAX_PESO_KG}" class="form-control" inputmode="decimal"></div>
          <div class="col-4"><label class="form-label small fw-semibold">Volumen (m³)</label><input name="DOMICILIO_MAX_VOLUMEN_M3" value="${cfg.DOMICILIO_MAX_VOLUMEN_M3}" class="form-control" inputmode="decimal"></div>
          <div class="col-4"><label class="form-label small fw-semibold">Unidades</label><input name="DOMICILIO_MAX_UNIDADES" value="${cfg.DOMICILIO_MAX_UNIDADES}" class="form-control" inputmode="decimal"></div>
        </div>
        <h6 class="fw-bold mt-4 mb-1">Peso y volumen por defecto de cada tipo de producto (por unidad)</h6>
        <p class="small text-muted mb-2">Se usan cuando un producto no tiene su propio peso en la sección <a href="#pesos">Pesos</a>. Déjalo vacío si no lo sabes.</p>
        <div class="row g-3">
          <c:forEach var="t" items="${tiposProducto}">
            <c:set var="kp" value="DOMICILIO_PESO_${t.key}"/><c:set var="kv" value="DOMICILIO_VOLUMEN_${t.key}"/>
            <div class="col-md-4">
              <div class="fw-semibold small mb-1"><c:out value="${t.value}"/></div>
              <div class="input-group input-group-sm mb-1"><input name="${kp}" value="${cfg[kp]}" class="form-control" placeholder="Peso" inputmode="decimal"><span class="input-group-text">kg</span></div>
              <div class="input-group input-group-sm"><input name="${kv}" value="${cfg[kv]}" class="form-control" placeholder="Volumen" inputmode="decimal"><span class="input-group-text">m³</span></div>
            </div>
          </c:forEach>
        </div>
        <h6 class="fw-bold mt-4 mb-1">Ubicación de la bodega</h6>
        <p class="small text-muted mb-2">Toca el mapa justo donde queda la bodega. Desde ese punto se mide la distancia a cada cliente.
          <c:if test="${!bodegaConfirmada}"><strong class="text-warning">Ahora es aproximada (centro de Bucaramanga): confírmala para cobrar por kilómetro.</strong></c:if></p>
        <div id="mapaBodega" class="mapa-entrega mb-2" style="height: 260px;"></div>
        <div class="row g-2 align-items-center">
          <div class="col-6 col-md-3"><input id="bLat" name="DOMICILIO_BODEGA_LAT" value="${cfg.DOMICILIO_BODEGA_LAT}" class="form-control form-control-sm" placeholder="Latitud"></div>
          <div class="col-6 col-md-3"><input id="bLng" name="DOMICILIO_BODEGA_LNG" value="${cfg.DOMICILIO_BODEGA_LNG}" class="form-control form-control-sm" placeholder="Longitud"></div>
          <div class="col-md-6"><div class="form-check"><input class="form-check-input" type="checkbox" name="confirmarBodega" id="confirmarBodega" ${bodegaConfirmada ? 'checked disabled' : ''}><label class="form-check-label small" for="confirmarBodega">Confirmo que el punto es la bodega</label></div></div>
        </div>
        <button class="btn btn-accent mt-3"><i class="bi bi-save me-1"></i>Guardar reglas</button>
      </form>
    </div>

    <%-- ================= Zonas ================= --%>
    <div class="card card-bodegazo p-4 mb-4" id="zonas">
      <h5 class="fw-bold mb-1"><i class="bi bi-map-fill text-accent me-2"></i>Zonas de cobertura y tarifas</h5>
      <p class="small text-muted mb-3">Una zona se reconoce por la ciudad y, si escribes barrios, por el barrio. Una zona sin barrios cubre toda la ciudad hasta la distancia indicada.
        Valor = tarifa de la zona + tarifa del vehículo + km × (valor km zona + valor km vehículo) + recargo; nunca menos que el mínimo.</p>
      <div class="table-responsive mb-3">
        <table class="table table-sm align-middle">
          <thead class="table-light"><tr><th>Zona</th><th>Ciudad</th><th>Barrios</th><th class="text-end">Hasta km</th><th class="text-end">Tarifa</th><th class="text-end">$/km</th><th class="text-end">Mínimo</th><th class="text-end">Recargo</th><th class="text-end">Gratis desde</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            <c:forEach var="z" items="${zonas}">
              <tr class="${z.activa ? '' : 'text-muted'}">
                <td class="fw-semibold"><c:out value="${z.nombre}"/></td><td><c:out value="${z.ciudad}"/></td>
                <td class="small" style="max-width: 200px;"><c:out value="${empty z.barrios ? 'Toda la ciudad' : z.barrios}"/></td>
                <td class="text-end"><c:out value="${z.kmHasta}"/></td>
                <td class="text-end"><fmt:formatNumber value="${z.tarifaBase}" maxFractionDigits="0"/></td>
                <td class="text-end"><fmt:formatNumber value="${z.costoPorKm}" maxFractionDigits="0"/></td>
                <td class="text-end"><fmt:formatNumber value="${z.costoMinimo}" maxFractionDigits="0"/></td>
                <td class="text-end"><fmt:formatNumber value="${z.recargo}" maxFractionDigits="0"/></td>
                <td class="text-end"><fmt:formatNumber value="${z.gratisDesde}" maxFractionDigits="0"/></td>
                <td class="small"><c:choose><c:when test="${!z.activa}">Inactiva</c:when><c:when test="${z.requiereCotizacion}">Cotización manual</c:when><c:otherwise>Automática</c:otherwise></c:choose></td>
                <td class="text-nowrap"><a href="?zona=${z.id}#zonas" class="btn btn-sm btn-outline-accent">Editar</a>
                  <form action="${ctx}/administracion/domicilios/zonas/${z.id}/eliminar" method="post" class="d-inline">${csrf}<button class="btn btn-sm btn-link text-danger" onclick="return confirm('¿Eliminar la zona?');"><i class="bi bi-trash"></i></button></form></td>
              </tr>
            </c:forEach>
            <c:if test="${empty zonas}"><tr><td colspan="11" class="text-muted text-center py-3">Aún no hay zonas.</td></tr></c:if>
          </tbody>
        </table>
      </div>
      <form action="${ctx}/administracion/domicilios/zonas" method="post" class="border rounded-4 p-3">
        ${csrf}
        <input type="hidden" name="id" value="${zonaForm.id}">
        <div class="fw-bold mb-2">${empty zonaForm.id ? 'Nueva zona' : 'Editar zona'}</div>
        <div class="row g-2">
          <div class="col-md-4"><label class="form-label small">Nombre</label><input name="nombre" value="<c:out value='${zonaForm.nombre}'/>" class="form-control" required placeholder="Ej.: Bucaramanga centro"></div>
          <div class="col-md-4"><label class="form-label small">Ciudad</label><input name="ciudad" value="<c:out value='${zonaForm.ciudad}'/>" class="form-control" required></div>
          <div class="col-md-4"><label class="form-label small">Hasta (km aprox., vacío = sin límite)</label><input name="kmHasta" value="${zonaForm.kmHasta}" class="form-control" inputmode="decimal"></div>
          <div class="col-12"><label class="form-label small">Barrios (separados por coma; vacío = toda la ciudad)</label><textarea name="barrios" rows="2" class="form-control"><c:out value="${zonaForm.barrios}"/></textarea></div>
          <div class="col-6 col-md-2"><label class="form-label small">Tarifa ($)</label><input name="tarifaBase" value="${zonaForm.tarifaBase}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">$ por km</label><input name="costoPorKm" value="${zonaForm.costoPorKm}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Mínimo ($)</label><input name="costoMinimo" value="${zonaForm.costoMinimo}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Recargo ($)</label><input name="recargo" value="${zonaForm.recargo}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Gratis desde ($)</label><input name="gratisDesde" value="${zonaForm.gratisDesde}" class="form-control" inputmode="decimal" placeholder="Opcional"></div>
          <div class="col-6 col-md-2 d-flex flex-column justify-content-end">
            <div class="form-check"><input type="hidden" name="_requiereCotizacion" value="on"><input class="form-check-input" type="checkbox" name="requiereCotizacion" id="zReq" ${zonaForm.requiereCotizacion ? 'checked' : ''}><label class="form-check-label small" for="zReq">Siempre cotizar a mano</label></div>
            <div class="form-check"><input type="hidden" name="_activa" value="on"><input class="form-check-input" type="checkbox" name="activa" id="zAct" ${zonaForm.activa ? 'checked' : ''}><label class="form-check-label small" for="zAct">Activa</label></div>
          </div>
        </div>
        <button class="btn btn-accent mt-3"><i class="bi bi-save me-1"></i>Guardar zona</button>
        <c:if test="${not empty zonaForm.id}"><a href="${ctx}/administracion/domicilios#zonas" class="btn btn-link mt-3">Nueva</a></c:if>
      </form>
    </div>

    <%-- ================= Vehículos ================= --%>
    <div class="card card-bodegazo p-4 mb-4" id="vehiculos">
      <h5 class="fw-bold mb-1"><i class="bi bi-truck-front-fill text-accent me-2"></i>Vehículos y capacidad</h5>
      <p class="small text-muted mb-3">El sistema elige el vehículo disponible más pequeño que aguante el peso, el volumen y el largo del material (las tejas miden hasta 5,9 m).</p>
      <div class="table-responsive mb-3">
        <table class="table table-sm align-middle">
          <thead class="table-light"><tr><th>Vehículo</th><th>Tipo</th><th class="text-end">Carga kg</th><th class="text-end">m³</th><th class="text-end">Largo máx.</th><th class="text-end">Tarifa</th><th class="text-end">$/km</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            <c:forEach var="v" items="${vehiculos}">
              <tr class="${v.activo ? '' : 'text-muted'}">
                <td class="fw-semibold"><c:out value="${v.etiqueta}"/></td><td><c:out value="${v.tipo}"/></td>
                <td class="text-end"><fmt:formatNumber value="${v.capacidadKg}" maxFractionDigits="0"/></td>
                <td class="text-end"><fmt:formatNumber value="${v.capacidadM3}" maxFractionDigits="2"/></td>
                <td class="text-end"><fmt:formatNumber value="${v.largoMaxM}" maxFractionDigits="2"/> m</td>
                <td class="text-end"><fmt:formatNumber value="${v.tarifaBase}" maxFractionDigits="0"/></td>
                <td class="text-end"><fmt:formatNumber value="${v.costoPorKm}" maxFractionDigits="0"/></td>
                <td class="small"><c:choose><c:when test="${!v.activo}">Inactivo</c:when><c:when test="${v.disponible}">Disponible</c:when><c:otherwise>No disponible</c:otherwise></c:choose></td>
                <td class="text-nowrap"><a href="?vehiculo=${v.id}#vehiculos" class="btn btn-sm btn-outline-accent">Editar</a>
                  <form action="${ctx}/administracion/domicilios/vehiculos/${v.id}/eliminar" method="post" class="d-inline">${csrf}<button class="btn btn-sm btn-link text-danger" onclick="return confirm('¿Eliminar el vehículo?');"><i class="bi bi-trash"></i></button></form></td>
              </tr>
            </c:forEach>
            <c:if test="${empty vehiculos}"><tr><td colspan="9" class="text-muted text-center py-3">Aún no hay vehículos.</td></tr></c:if>
          </tbody>
        </table>
      </div>
      <form action="${ctx}/administracion/domicilios/vehiculos" method="post" class="border rounded-4 p-3">
        ${csrf}
        <input type="hidden" name="id" value="${vehiculoForm.id}">
        <div class="fw-bold mb-2">${empty vehiculoForm.id ? 'Nuevo vehículo' : 'Editar vehículo'}</div>
        <div class="row g-2">
          <div class="col-md-4"><label class="form-label small">Nombre</label><input name="nombre" value="<c:out value='${vehiculoForm.nombre}'/>" class="form-control" required placeholder="Ej.: Camioneta NHR"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Tipo</label>
            <select name="tipo" class="form-select"><c:forEach var="t" items="${['MOTO','CARRO','CAMIONETA','CAMION','OTRO']}"><option ${vehiculoForm.tipo == t ? 'selected' : ''}>${t}</option></c:forEach></select></div>
          <div class="col-6 col-md-2"><label class="form-label small">Placa</label><input name="placa" value="<c:out value='${vehiculoForm.placa}'/>" class="form-control"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Carga (kg)</label><input name="capacidadKg" value="${vehiculoForm.capacidadKg}" class="form-control" required inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Volumen (m³)</label><input name="capacidadM3" value="${vehiculoForm.capacidadM3}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Largo máx. (m)</label><input name="largoMaxM" value="${vehiculoForm.largoMaxM}" class="form-control" required inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">Tarifa ($)</label><input name="tarifaBase" value="${vehiculoForm.tarifaBase}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-2"><label class="form-label small">$ por km</label><input name="costoPorKm" value="${vehiculoForm.costoPorKm}" class="form-control" inputmode="decimal"></div>
          <div class="col-6 col-md-3 d-flex flex-column justify-content-end">
            <div class="form-check"><input type="hidden" name="_disponible" value="on"><input class="form-check-input" type="checkbox" name="disponible" id="vDisp" ${vehiculoForm.disponible ? 'checked' : ''}><label class="form-check-label small" for="vDisp">Disponible para domicilios</label></div>
            <div class="form-check"><input type="hidden" name="_activo" value="on"><input class="form-check-input" type="checkbox" name="activo" id="vAct" ${vehiculoForm.activo ? 'checked' : ''}><label class="form-check-label small" for="vAct">Activo</label></div>
          </div>
        </div>
        <button class="btn btn-accent mt-3"><i class="bi bi-save me-1"></i>Guardar vehículo</button>
        <c:if test="${not empty vehiculoForm.id}"><a href="${ctx}/administracion/domicilios#vehiculos" class="btn btn-link mt-3">Nuevo</a></c:if>
      </form>
    </div>

    <%-- ================= Conductores ================= --%>
    <div class="card card-bodegazo p-4 mb-4" id="conductores">
      <h5 class="fw-bold mb-3"><i class="bi bi-person-badge-fill text-accent me-2"></i>Domiciliarios y conductores</h5>
      <div class="table-responsive mb-3">
        <table class="table table-sm align-middle">
          <thead class="table-light"><tr><th>Nombre</th><th>Teléfono</th><th>Documento</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            <c:forEach var="cd" items="${conductores}">
              <tr class="${cd.activo ? '' : 'text-muted'}"><td class="fw-semibold"><c:out value="${cd.nombre}"/></td><td><c:out value="${cd.telefono}"/></td><td><c:out value="${cd.documento}"/></td><td class="small">${cd.activo ? 'Activo' : 'Inactivo'}</td>
                <td class="text-nowrap"><a href="?conductor=${cd.id}#conductores" class="btn btn-sm btn-outline-accent">Editar</a>
                  <form action="${ctx}/administracion/domicilios/conductores/${cd.id}/eliminar" method="post" class="d-inline">${csrf}<button class="btn btn-sm btn-link text-danger" onclick="return confirm('¿Eliminar el conductor?');"><i class="bi bi-trash"></i></button></form></td></tr>
            </c:forEach>
            <c:if test="${empty conductores}"><tr><td colspan="5" class="text-muted text-center py-3">Aún no hay conductores.</td></tr></c:if>
          </tbody>
        </table>
      </div>
      <form action="${ctx}/administracion/domicilios/conductores" method="post" class="row g-2 align-items-end border rounded-4 p-3 mx-0">
        ${csrf}
        <input type="hidden" name="id" value="${conductorForm.id}">
        <div class="col-md-4"><label class="form-label small">Nombre</label><input name="nombre" value="<c:out value='${conductorForm.nombre}'/>" class="form-control" required></div>
        <div class="col-md-3"><label class="form-label small">Teléfono</label><input name="telefono" value="<c:out value='${conductorForm.telefono}'/>" class="form-control"></div>
        <div class="col-md-2"><label class="form-label small">Documento</label><input name="documento" value="<c:out value='${conductorForm.documento}'/>" class="form-control"></div>
        <div class="col-md-1"><div class="form-check"><input type="hidden" name="_activo" value="on"><input class="form-check-input" type="checkbox" name="activo" id="cAct" ${empty conductorForm.id || conductorForm.activo ? 'checked' : ''}><label class="form-check-label small" for="cAct">Activo</label></div></div>
        <div class="col-md-2 d-grid"><button class="btn btn-accent">${empty conductorForm.id ? 'Agregar' : 'Guardar'}</button></div>
      </form>
    </div>

    <%-- ================= Pesos ================= --%>
    <div class="card card-bodegazo p-4 mb-4" id="pesos">
      <h5 class="fw-bold mb-1"><i class="bi bi-box-seam-fill text-accent me-2"></i>Peso y volumen de cada producto</h5>
      <p class="small text-muted mb-3">Por unidad de venta (una teja, un rollo, un galón...). Si lo dejas vacío se usa el valor por defecto del tipo de producto.</p>
      <form action="${ctx}/administracion/domicilios/pesos" method="post">
        ${csrf}
        <div class="table-responsive" style="max-height: 520px;">
          <table class="table table-sm align-middle">
            <thead class="table-light sticky-top"><tr><th>Producto</th><th>Tipo</th><th class="text-end">Largo</th><th style="width: 130px;">Peso (kg)</th><th style="width: 130px;">Volumen (m³)</th></tr></thead>
            <tbody>
              <c:forEach var="p" items="${productos}">
                <tr class="${p.activo ? '' : 'text-muted'}">
                  <td><c:out value="${p.nombre}"/> <code class="small"><c:out value="${p.codigo}"/></code></td>
                  <td class="small"><c:out value="${tiposProducto[p.tipoProducto]}"/></td>
                  <td class="text-end small"><c:if test="${not empty p.largoM}"><fmt:formatNumber value="${p.largoM}" maxFractionDigits="2"/> m</c:if></td>
                  <td><input name="peso_${p.id}" value="${logistica[p.id].pesoKg}" class="form-control form-control-sm" inputmode="decimal"></td>
                  <td><input name="vol_${p.id}" value="${logistica[p.id].volumenM3}" class="form-control form-control-sm" inputmode="decimal"></td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
        <button class="btn btn-accent mt-2"><i class="bi bi-save me-1"></i>Guardar pesos</button>
      </form>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${ctx}/vendor/leaflet/leaflet.js"></script>
<script>
  (function () {
    if (typeof L === 'undefined') return;
    var lat = document.getElementById('bLat'), lng = document.getElementById('bLng');
    var p = [parseFloat(lat.value) || 7.1193, parseFloat(lng.value) || -73.1227];
    var m = L.map('mapaBodega', { scrollWheelZoom: false }).setView(p, 15);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { maxZoom: 19,
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>' }).addTo(m);
    var mk = L.marker(p, { draggable: true }).addTo(m);
    function fijar(ll) { lat.value = ll.lat.toFixed(6); lng.value = ll.lng.toFixed(6); mk.setLatLng(ll); }
    m.on('click', function (e) { fijar(e.latlng); });
    mk.on('dragend', function () { fijar(mk.getLatLng()); });
  })();
</script>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
