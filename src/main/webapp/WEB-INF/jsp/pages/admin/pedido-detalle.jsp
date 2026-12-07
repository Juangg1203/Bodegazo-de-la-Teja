<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <a href="${pageContext.request.contextPath}/administracion/pedidos" class="small"><i class="bi bi-arrow-left me-1"></i>Gestión de pedidos</a>
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mt-2 mb-4">
      <div>
        <h1 class="fw-bold mb-1"><c:out value="${pedido.numero}"/></h1>
        <div class="text-muted small"><c:out value="${pedido.fechaTexto}"/> · Cotización #<c:out value="${pedido.cotizacion.id}"/><c:if test="${not empty pedido.ventaId}"> · <a href="${pageContext.request.contextPath}/ventas/${pedido.ventaId}">Venta #<c:out value="${pedido.ventaId}"/></a></c:if></div>
      </div>
      <div class="d-flex gap-2 align-items-center flex-wrap">
        <a href="${pageContext.request.contextPath}/pedidos/${pedido.id}/remision.pdf" class="btn btn-sm btn-outline-accent"><i class="bi bi-file-earmark-arrow-down-fill me-1"></i>Remisión PDF</a>
        <span class="badge-estado p-${pedido.estadoPago} fs-6">Pago: <c:out value="${pedido.estadoPagoTexto}"/></span>
        <span class="badge-estado e-${pedido.estado} fs-6"><c:out value="${pedido.estadoTexto}"/></span>
      </div>
    </div>

    <c:if test="${not empty mensaje}"><div class="alert alert-success"><i class="bi bi-check-circle-fill me-2"></i><c:out value="${mensaje}"/></div></c:if>
    <c:if test="${not empty error}"><div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/></div></c:if>
    <c:if test="${pedido.estadoPago == 'DEVOLUCION_PENDIENTE'}"><div class="alert alert-warning"><i class="bi bi-cash-coin me-2"></i>Este pedido se canceló después de pagado: hay que devolverle el dinero al cliente.</div></c:if>

    <div class="row g-4 align-items-start">
      <div class="col-lg-7">
        <%-- ====== Acciones ====== --%>
        <c:if test="${!pedido.cancelado && pedido.estado != 'ENTREGADO'}">
          <div class="card card-bodegazo p-4 mb-4">
            <h5 class="fw-bold mb-3"><i class="bi bi-lightning-charge-fill text-accent me-2"></i>Qué sigue</h5>

            <c:if test="${pedido.estadoDomicilio == 'PENDIENTE_COTIZACION' || pedido.estadoDomicilio == 'COTIZADO'}">
              <div class="border rounded-4 p-3 mb-3">
                <div class="fw-bold mb-1">${pedido.estadoDomicilio == 'COTIZADO' ? 'Cambiar el valor del domicilio' : 'Cotizar el domicilio'}</div>
                <c:forEach var="cd" items="${cotizacionesDomicilio}"><div class="small text-muted mb-2">Motivo: <c:out value="${cd.motivo}"/></div></c:forEach>
                <form action="${pageContext.request.contextPath}/administracion/pedidos/${pedido.id}/cotizar-domicilio" method="post" class="row g-2">
                  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                  <div class="col-sm-4"><label class="form-label small">Valor ($)</label><input type="number" name="valor" min="0" step="100" required class="form-control" value="${pedido.estadoDomicilio == 'COTIZADO' ? pedido.costoDomicilio.intValue() : ''}"></div>
                  <div class="col-sm-8"><label class="form-label small">Vehículo</label>
                    <select name="vehiculoId" class="form-select"><option value="">Sin definir</option>
                      <c:forEach var="v" items="${vehiculos}"><option value="${v.id}" ${pedido.vehiculoSugerido.id == v.id ? 'selected' : ''}><c:out value="${v.etiqueta}"/> · <fmt:formatNumber value="${v.capacidadKg}" maxFractionDigits="0"/> kg</option></c:forEach>
                    </select></div>
                  <div class="col-12"><input type="text" name="nota" maxlength="500" class="form-control" placeholder="Nota para el cliente (opcional): ej. incluye cargue y descargue"></div>
                  <div class="col-12"><button class="btn btn-accent"><i class="bi bi-send-fill me-1"></i>Enviar valor al cliente</button></div>
                </form>
              </div>
            </c:if>

            <c:if test="${pedido.pagable || pedido.estadoPago == 'CONTRA_ENTREGA'}">
              <div class="border rounded-4 p-3 mb-3">
                <div class="fw-bold mb-1">Registrar pago recibido en la bodega</div>
                <div class="small text-muted mb-2">Total a cobrar: <strong><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></strong>. Al registrarlo se genera la venta y se descuenta el inventario.</div>
                <form action="${pageContext.request.contextPath}/administracion/pedidos/${pedido.id}/registrar-pago" method="post" class="d-flex gap-2 flex-wrap">
                  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                  <select name="medio" class="form-select w-auto"><c:forEach var="m" items="${mediosPago}"><option value="${m}"><c:out value="${m}"/></option></c:forEach></select>
                  <button class="btn btn-accent" onclick="return confirm('¿Confirmas que recibiste el pago?');"><i class="bi bi-cash-coin me-1"></i>Registrar pago</button>
                </form>
              </div>
            </c:if>
            <c:if test="${pedido.pagable}">
              <div class="border rounded-4 p-3 mb-3">
                <div class="fw-bold mb-1">Autorizar pago contra entrega</div>
                <div class="small text-muted mb-2">Solo si decides despachar sin pago previo. Aparta el inventario y el cobro se registra al entregar.</div>
                <form action="${pageContext.request.contextPath}/administracion/pedidos/${pedido.id}/contra-entrega" method="post" class="d-flex gap-2 flex-wrap">
                  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                  <input type="text" name="nota" class="form-control w-auto flex-grow-1" maxlength="300" placeholder="Motivo (opcional)">
                  <button class="btn btn-outline-accent" onclick="return confirm('¿Autorizas despachar este pedido y cobrarlo al entregar?');">Autorizar</button>
                </form>
              </div>
            </c:if>

            <c:if test="${not empty siguientes}">
              <div class="border rounded-4 p-3 mb-3">
                <div class="fw-bold mb-2">Actualizar estado</div>
                <form action="${pageContext.request.contextPath}/administracion/pedidos/${pedido.id}/estado" method="post" class="d-flex gap-2 flex-wrap">
                  <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                  <c:forEach var="s" items="${siguientes}">
                    <c:choose>
                      <c:when test="${pedido.estado == 'PREPARADO' && s == 'EN_PREPARACION'}">
                        <button class="btn btn-outline-secondary" name="nuevo" value="${s}"><i class="bi bi-arrow-left-circle me-1"></i>Devolver a preparación</button>
                      </c:when>
                      <c:otherwise>
                        <button class="btn btn-accent" name="nuevo" value="${s}"><i class="bi bi-arrow-right-circle me-1"></i><c:out value="${nombresEstado[s]}"/></button>
                      </c:otherwise>
                    </c:choose>
                  </c:forEach>
                  <input type="text" name="nota" class="form-control" maxlength="300" placeholder="Nota (opcional)">
                </form>
              </div>
            </c:if>
            <c:if test="${pedido.estado == 'PREPARADO' && !pedido.recogeEnBodega}">
              <a href="${pageContext.request.contextPath}/administracion/rutas" class="btn btn-outline-accent mb-3"><i class="bi bi-signpost-split-fill me-1"></i>Asignar a una ruta</a>
            </c:if>
            <c:if test="${!pedido.puedeDespacharse && !pedido.pagable && pedido.estadoDomicilio != 'PENDIENTE_COTIZACION' && pedido.estadoDomicilio != 'COTIZADO'}">
              <p class="small text-muted mb-2">Esperando que el cliente acepte el domicilio o elija cómo pagar.</p>
            </c:if>

            <details class="mt-2">
              <summary class="small text-danger">Cancelar pedido</summary>
              <form action="${pageContext.request.contextPath}/administracion/pedidos/${pedido.id}/cancelar" method="post" class="d-flex gap-2 mt-2">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <input type="text" name="motivo" class="form-control" maxlength="300" placeholder="Motivo (se le muestra al cliente)">
                <button class="btn btn-outline-danger" onclick="return confirm('¿Cancelar el pedido? Si estaba pagado, el inventario vuelve y queda pendiente la devolución del dinero.');">Cancelar</button>
              </form>
            </details>
          </div>
        </c:if>

        <div class="card card-bodegazo p-0 overflow-hidden mb-4">
          <table class="table align-middle mb-0">
            <thead class="table-light"><tr><th>Producto</th><th class="text-end">Cantidad</th><th class="text-end">Precio</th><th class="text-end">Subtotal</th></tr></thead>
            <tbody>
              <c:forEach var="d" items="${pedido.cotizacion.detalles}">
                <tr><td><c:out value="${d.producto.nombre}"/> <code class="small"><c:out value="${d.producto.codigo}"/></code></td>
                  <td class="text-end"><fmt:formatNumber value="${d.cantidad}" maxFractionDigits="2"/></td>
                  <td class="text-end"><fmt:formatNumber value="${d.precioUnitario}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
                  <td class="text-end"><fmt:formatNumber value="${d.subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td></tr>
              </c:forEach>
              <tr><td colspan="3" class="text-end">Productos</td><td class="text-end fw-bold"><fmt:formatNumber value="${pedido.subtotalProductos}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td></tr>
              <tr><td colspan="3" class="text-end">Domicilio (<c:out value="${pedido.estadoDomicilioTexto}"/>)</td><td class="text-end fw-bold"><fmt:formatNumber value="${pedido.costoDomicilio}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td></tr>
              <tr class="table-light"><td colspan="3" class="text-end fw-bold">Total</td><td class="text-end fw-bold"><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td></tr>
            </tbody>
          </table>
        </div>

        <div class="card card-bodegazo p-4 mb-4">
          <h6 class="fw-bold mb-3">Historial y operaciones</h6>
          <ul class="historial">
            <c:forEach var="h" items="${pedido.historial}">
              <li><div class="fw-semibold"><c:out value="${h.estadoNuevoTexto}"/></div>
                <c:if test="${not empty h.nota}"><div class="small"><c:out value="${h.nota}"/></div></c:if>
                <div class="fecha"><c:out value="${h.fechaTexto}"/> · <c:out value="${empty h.usuario ? 'Sistema' : h.usuario.nombre}"/></div></li>
            </c:forEach>
          </ul>
        </div>

        <c:if test="${not empty pagos}">
          <div class="card card-bodegazo p-0 overflow-hidden mb-4">
            <div class="px-3 pt-3 fw-bold">Pagos en línea (Wompi)</div>
            <table class="table table-sm align-middle mb-0 small">
              <thead class="table-light"><tr><th>Referencia</th><th>Estado</th><th>Método</th><th class="text-end">Valor</th><th>Nota</th></tr></thead>
              <tbody>
                <c:forEach var="pg" items="${pagos}">
                  <tr><td><code><c:out value="${pg.referencia}"/></code></td><td><c:out value="${pg.estado}"/></td><td><c:out value="${pg.metodo}"/></td>
                    <td class="text-end"><fmt:formatNumber value="${pg.montoCentavos / 100}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
                    <td><c:out value="${pg.observacion}"/></td></tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:if>
      </div>

      <div class="col-lg-5">
        <div class="card card-bodegazo p-4 mb-3">
          <h6 class="fw-bold mb-2"><i class="bi bi-person-fill text-accent me-1"></i>Cliente</h6>
          <p class="mb-1 fw-semibold"><c:out value="${pedido.direccion.nombreContacto}"/></p>
          <p class="mb-1 small"><i class="bi bi-phone me-1"></i><c:out value="${pedido.direccion.celular}"/> · <i class="bi bi-envelope me-1"></i><c:out value="${pedido.direccion.correo}"/></p>
          <p class="small text-muted mb-2">Cuenta: <c:out value="${pedido.cliente.nombre} ${pedido.cliente.apellido}"/> · Doc. <c:out value="${pedido.cliente.numeroDocumento}"/></p>
          <c:if test="${not empty whatsappCliente}">
            <a href="${whatsappCliente}" target="_blank" rel="noopener" class="btn btn-sm btn-whatsapp"><i class="bi bi-whatsapp me-1"></i>Escribirle por WhatsApp</a>
          </c:if>
        </div>

        <div class="card card-bodegazo p-4 mb-3">
          <h6 class="fw-bold mb-2"><i class="bi bi-geo-alt-fill text-accent me-1"></i>Entrega</h6>
          <c:choose>
            <c:when test="${pedido.recogeEnBodega}"><p class="mb-0">Recoge en la bodega.</p></c:when>
            <c:otherwise>
              <p class="mb-1"><c:out value="${pedido.direccion.direccion}"/><c:if test="${not empty pedido.direccion.complemento}">, <c:out value="${pedido.direccion.complemento}"/></c:if></p>
              <p class="small mb-1"><c:out value="${pedido.direccion.barrio}"/> · <c:out value="${pedido.direccion.ciudad}"/>, <c:out value="${pedido.direccion.departamento}"/></p>
              <c:if test="${not empty pedido.direccion.indicaciones}"><p class="small mb-1"><i class="bi bi-chat-left-text me-1"></i><c:out value="${pedido.direccion.indicaciones}"/></p></c:if>
              <c:if test="${pedido.direccion.tieneUbicacion}">
                <a class="btn btn-sm btn-outline-secondary mt-1" target="_blank" rel="noopener"
                   href="https://www.openstreetmap.org/?mlat=${pedido.direccion.latitud}&mlon=${pedido.direccion.longitud}#map=18/${pedido.direccion.latitud}/${pedido.direccion.longitud}"><i class="bi bi-map me-1"></i>Ver punto en el mapa</a>
              </c:if>
            </c:otherwise>
          </c:choose>
          <hr>
          <div class="small">
            <div><strong>Domicilio:</strong> <c:out value="${pedido.estadoDomicilioTexto}"/></div>
            <c:if test="${not empty pedido.detalleDomicilio}"><div class="text-muted"><c:out value="${pedido.detalleDomicilio}"/></div></c:if>
            <c:if test="${not empty pedido.pesoTotalKg}"><div>Peso: <fmt:formatNumber value="${pedido.pesoTotalKg}" maxFractionDigits="1"/> kg<c:if test="${not empty pedido.volumenTotalM3}"> · Volumen: <fmt:formatNumber value="${pedido.volumenTotalM3}" maxFractionDigits="2"/> m³</c:if></div></c:if>
            <c:if test="${not empty pedido.distanciaKm}"><div>Distancia aprox.: <fmt:formatNumber value="${pedido.distanciaKm}" maxFractionDigits="1"/> km</div></c:if>
            <c:if test="${not empty pedido.vehiculoSugerido}"><div>Vehículo sugerido: <c:out value="${pedido.vehiculoSugerido.etiqueta}"/></div></c:if>
            <c:if test="${not empty entrega}"><div class="mt-2">Ruta: <a href="${pageContext.request.contextPath}/administracion/rutas/${entrega.ruta.id}"><c:out value="${entrega.ruta.numero}"/></a> · <c:out value="${entrega.estadoTexto}"/></div></c:if>
          </div>
        </div>

        <div class="card card-bodegazo p-4 mb-3 small">
          <div><strong>Método elegido:</strong> <c:out value="${pedido.metodoPagoTexto}"/></div>
          <c:if test="${not empty pedido.medioPagoRegistrado}"><div><strong>Pagó con:</strong> <c:out value="${pedido.medioPagoRegistrado}"/></div></c:if>
        </div>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
