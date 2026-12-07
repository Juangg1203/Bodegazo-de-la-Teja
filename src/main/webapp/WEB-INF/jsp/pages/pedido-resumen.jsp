<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <ol class="pasos-compra">
      <li class="hecho"><span class="num"><i class="bi bi-check"></i></span>Carrito</li>
      <li class="hecho"><span class="num"><i class="bi bi-check"></i></span>Datos de entrega</li>
      <li class="activo"><span class="num">3</span>Resumen y pago</li>
    </ol>
    <div class="mb-4">
      <span class="eyebrow">Resumen de tu compra</span>
      <h1 class="fw-bold mt-2 mb-1">Revisa y elige cómo pagar</h1>
    </div>

    <c:if test="${not empty faltantes}">
      <div class="alert alert-warning"><i class="bi bi-exclamation-triangle-fill me-2"></i>
        No hay inventario suficiente de: <strong><c:out value="${fn:join(faltantes.toArray(), '; ')}"/></strong>.
        <a href="${pageContext.request.contextPath}/cotizaciones/carrito" class="alert-link">Ajusta las cantidades</a>.
      </div>
    </c:if>

    <div class="row g-4 align-items-start">
      <div class="col-lg-7">
        <div class="card card-bodegazo p-0 overflow-hidden mb-4">
          <div class="table-responsive">
            <table class="table align-middle mb-0">
              <thead class="table-light">
                <tr><th>Producto</th><th class="text-end">Cantidad</th><th class="text-end">Precio unitario</th><th class="text-end">Subtotal</th></tr>
              </thead>
              <tbody>
                <c:forEach var="item" items="${carrito}">
                  <tr>
                    <td>
                      <div class="d-flex align-items-center gap-2">
                        <span class="item-compra p-0 border-0"><span class="foto">
                          <c:choose>
                            <c:when test="${not empty imagenes[item.productoId]}"><img src="<c:out value='${imagenes[item.productoId]}'/>" alt="" loading="lazy"></c:when>
                            <c:otherwise><i class="bi bi-box-seam"></i></c:otherwise>
                          </c:choose>
                        </span></span>
                        <span class="fw-bold"><c:out value="${item.nombre}"/></span>
                      </div>
                    </td>
                    <td class="text-end"><fmt:formatNumber value="${item.cantidad}" maxFractionDigits="2"/></td>
                    <td class="text-end"><fmt:formatNumber value="${item.precioUnitario}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
                    <td class="text-end fw-bold"><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </div>

        <div class="card card-bodegazo p-4 mb-4">
          <h5 class="fw-bold mb-3"><i class="bi bi-geo-alt-fill text-accent me-2"></i>Entrega</h5>
          <p class="mb-1"><strong><c:out value="${datos.nombreCompleto}"/></strong> · <c:out value="${datos.celular}"/> · <c:out value="${datos.correo}"/></p>
          <c:choose>
            <c:when test="${datos.domicilio}">
              <p class="mb-1"><c:out value="${datos.direccion}"/><c:if test="${not empty datos.complemento}">, <c:out value="${datos.complemento}"/></c:if></p>
              <p class="text-muted small mb-1"><c:out value="${datos.barrio}"/> · <c:out value="${datos.ciudad}"/>, <c:out value="${datos.departamento}"/>
                <c:if test="${not empty datos.latitud}"> · <i class="bi bi-pin-map-fill"></i> ubicación marcada en el mapa</c:if></p>
              <c:if test="${not empty datos.indicaciones}"><p class="small mb-0"><i class="bi bi-chat-left-text me-1"></i><c:out value="${datos.indicaciones}"/></p></c:if>
            </c:when>
            <c:otherwise><p class="mb-0">Recoges en la bodega: <c:out value="${empresaDireccion}"/></p></c:otherwise>
          </c:choose>
          <a href="${pageContext.request.contextPath}/pedidos/finalizar" class="btn btn-sm btn-outline-accent mt-3"><i class="bi bi-pencil me-1"></i>Cambiar datos</a>
        </div>

        <c:choose>
          <c:when test="${domicilio.calculado}">
            <div class="aviso-domicilio ok mb-4"><i class="bi bi-truck"></i>
              <div><strong>Domicilio calculado: <fmt:formatNumber value="${domicilio.costo}" type="currency" currencySymbol="$" maxFractionDigits="0"/></strong>
                <div class="small">Según tu zona, la distancia y el tamaño del pedido<c:if test="${domicilio.costo == 0}"> (¡te sale gratis!)</c:if>.</div></div>
            </div>
          </c:when>
          <c:when test="${domicilio.pendiente}">
            <div class="aviso-domicilio pendiente mb-4"><i class="bi bi-hourglass-split"></i>
              <div><strong>Tu pedido requiere una cotización especial de transporte.</strong>
                La bodega revisará la dirección y los materiales para confirmar el costo del domicilio.
                <c:if test="${domicilio.faltaUbicacion}">
                  <div class="small mt-2"><i class="bi bi-lightbulb me-1"></i>Si <a href="${pageContext.request.contextPath}/pedidos/finalizar">marcas tu ubicación en el mapa</a>, puede que lo calculemos al instante.</div>
                </c:if>
              </div>
            </div>
          </c:when>
          <c:otherwise>
            <div class="aviso-domicilio info mb-4"><i class="bi bi-shop"></i>
              <div><strong>Recoges en la bodega, sin costo de domicilio.</strong> Te avisamos cuando esté listo.</div>
            </div>
          </c:otherwise>
        </c:choose>
      </div>

      <div class="col-lg-5">
        <div class="resumen-total">
          <div class="card card-bodegazo p-4 mb-3">
            <div class="d-flex justify-content-between mb-1"><span>Subtotal productos</span><span><fmt:formatNumber value="${subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span></div>
            <div class="d-flex justify-content-between mb-2"><span>Domicilio</span>
              <span>
                <c:choose>
                  <c:when test="${domicilio.pendiente}"><span class="badge-estado p-PENDIENTE">Por cotizar</span></c:when>
                  <c:otherwise><fmt:formatNumber value="${domicilio.costo}" type="currency" currencySymbol="$" maxFractionDigits="0"/></c:otherwise>
                </c:choose>
              </span>
            </div>
            <div class="total-caja">
              <div class="rotulo">Total</div>
              <div class="monto"><fmt:formatNumber value="${total}" type="currency" currencySymbol="$" maxFractionDigits="0"/><c:if test="${domicilio.pendiente}"> + domicilio</c:if></div>
              <div class="detalle mt-1"><i class="bi bi-info-circle me-1"></i>IVA incluido</div>
            </div>
          </div>

          <form action="${pageContext.request.contextPath}/pedidos/crear" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <c:choose>
              <c:when test="${domicilio.pendiente}">
                <button type="submit" name="metodo" value="COTIZAR" class="btn btn-accent btn-lg w-100" ${not empty faltantes ? 'disabled' : ''}>
                  <i class="bi bi-send-fill me-1"></i> Enviar solicitud de cotización
                </button>
                <p class="small text-muted mt-2 mb-0">Todavía no pagas nada. Cuando la bodega confirme el valor del domicilio, te avisamos en <strong>Mis pedidos</strong> para que lo aceptes y elijas cómo pagar.</p>
              </c:when>
              <c:otherwise>
                <p class="fw-semibold mb-2">¿Cómo quieres comprar?</p>
                <div class="border rounded-4 p-3 mb-3 bg-white">
                  <div class="fw-bold mb-1"><i class="bi bi-globe2 text-accent me-1"></i>Comprar por Internet</div>
                  <div class="small text-muted mb-2">Pagas aquí mismo con tarjeta, PSE, Nequi o Bancolombia (página segura de Wompi) y sigues tu pedido en <strong>Mis pedidos</strong>: preparación, ruta de entrega, en camino y entregado.</div>
                  <c:choose>
                    <c:when test="${pagoEnLineaDisponible}">
                      <c:forEach var="r" items="${renglonesEnLinea}">
                        <div class="d-flex justify-content-between small">
                          <span class="text-truncate me-2"><fmt:formatNumber value="${r.cantidad}" maxFractionDigits="2"/> × <c:out value="${r.nombre}"/></span>
                          <span><fmt:formatNumber value="${r.subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span>
                        </div>
                      </c:forEach>
                      <div class="small text-muted mt-1">Los precios por Internet incluyen el costo de la pasarela de pago.</div>
                      <div class="d-flex justify-content-between fw-bold mt-1 mb-2"><span>Total por Internet</span><span><fmt:formatNumber value="${totalEnLinea}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span></div>
                      <button type="submit" name="metodo" value="WOMPI" class="btn btn-accent w-100" ${not empty faltantes ? 'disabled' : ''}>
                        <i class="bi bi-lock-fill me-1"></i> Comprar y pagar por Internet
                      </button>
                    </c:when>
                    <c:otherwise>
                      <button type="button" class="btn btn-accent w-100" disabled><i class="bi bi-clock me-1"></i> Disponible muy pronto</button>
                      <div class="small text-muted mt-1">El pago por Internet se activa cuando la bodega termine de conectar la pasarela de pago. Mientras tanto, compra por WhatsApp.</div>
                    </c:otherwise>
                  </c:choose>
                </div>
                <div class="border rounded-4 p-3 bg-white">
                  <div class="fw-bold mb-1"><i class="bi bi-whatsapp text-success me-1"></i>Comprar por WhatsApp</div>
                  <div class="small text-muted mb-2">Sin recargo. Te generamos la <strong>remisión</strong> de tu pedido para enviarla a la bodega por WhatsApp, y pagas por Nequi, consignación o en la bodega. También puedes seguir tu pedido en <strong>Mis pedidos</strong>.</div>
                  <c:if test="${not empty cuentasPago}">
                    <div class="cuentas-pago small mb-2">
                      <div class="fw-semibold mb-1">Cuentas para pagar:</div>
                      <c:forEach var="cta" items="${cuentasPago}"><div><i class="bi bi-bank me-1 text-accent"></i><c:out value="${cta}"/></div></c:forEach>
                    </div>
                  </c:if>
                  <div class="d-flex justify-content-between fw-bold mb-2"><span>Total</span><span><fmt:formatNumber value="${total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span></div>
                  <button type="submit" name="metodo" value="BODEGA" class="btn btn-success w-100" ${not empty faltantes ? 'disabled' : ''}>
                    <i class="bi bi-whatsapp me-1"></i> Confirmar y enviar remisión por WhatsApp
                  </button>
                </div>
              </c:otherwise>
            </c:choose>
          </form>
        </div>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
