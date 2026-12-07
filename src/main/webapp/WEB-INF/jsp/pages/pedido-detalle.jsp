<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <a href="${pageContext.request.contextPath}/pedidos" class="small"><i class="bi bi-arrow-left me-1"></i>Mis pedidos</a>
    <div class="d-flex justify-content-between align-items-end flex-wrap gap-3 mt-2 mb-4">
      <div>
        <span class="eyebrow">Pedido</span>
        <h1 class="fw-bold mt-2 mb-0"><c:out value="${pedido.numero}"/></h1>
        <div class="text-muted small">Comprado el <c:out value="${pedido.fechaTexto}"/></div>
      </div>
      <div class="d-flex gap-2 align-items-center flex-wrap">
        <c:if test="${!pedido.cancelado}">
          <a href="${pageContext.request.contextPath}/pedidos/${pedido.id}/remision.pdf" class="btn btn-sm btn-outline-accent"><i class="bi bi-file-earmark-arrow-down-fill me-1"></i>Descargar remisión</a>
        </c:if>
        <span class="badge-estado e-${pedido.estado} fs-6"><c:out value="${pedido.estadoTexto}"/></span>
      </div>
    </div>

    <c:if test="${not empty mensaje}">
      <div class="alert alert-success"><i class="bi bi-check-circle-fill me-2"></i><c:out value="${mensaje}"/></div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/></div>
    </c:if>

    <%-- Avisos destacados: despachado / entregado --%>
    <c:if test="${pedido.estado == 'EN_CAMINO'}">
      <div class="aviso-domicilio info mb-4"><i class="bi bi-truck"></i>
        <div><strong>¡Tu pedido va en camino!</strong>
          <c:if test="${not empty entrega}"> Lo lleva <c:out value="${entrega.ruta.conductor.nombre}"/><c:if test="${not empty entrega.ruta.conductor.telefono}"> (<c:out value="${entrega.ruta.conductor.telefono}"/>)</c:if>.</c:if>
          <c:if test="${pedido.estadoPago == 'CONTRA_ENTREGA'}"> Ten listo el pago de <fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/>.</c:if>
        </div>
      </div>
    </c:if>
    <c:if test="${pedido.estado == 'ENTREGADO'}">
      <div class="aviso-domicilio ok mb-4"><i class="bi bi-house-check-fill"></i><div><strong>Pedido entregado.</strong> ¡Gracias por comprar en Bodegazo de la Teja!</div></div>
    </c:if>
    <c:if test="${pedido.cancelado}">
      <div class="aviso-domicilio pendiente mb-4"><i class="bi bi-x-circle-fill"></i><div><strong>Este pedido fue cancelado.</strong>
        <c:if test="${pedido.estadoPago == 'DEVOLUCION_PENDIENTE'}"> La bodega te devolverá el dinero pagado.</c:if></div></div>
    </c:if>

    <%-- Línea de tiempo --%>
    <c:if test="${!pedido.cancelado}">
      <div class="card card-bodegazo p-4 mb-4">
        <ol class="linea-tiempo">
          <c:forEach var="paso" items="${pasos}">
            <li class="${paso.hecho ? 'hecho' : ''} ${paso.actual ? 'actual' : ''}">
              <span class="punto"><c:if test="${paso.hecho}"><i class="bi bi-check-lg"></i></c:if></span>
              <c:out value="${paso.texto}"/>
            </li>
          </c:forEach>
        </ol>
      </div>
    </c:if>

    <div class="row g-4 align-items-start">
      <div class="col-lg-7">
        <%-- Acciones pendientes del cliente --%>
        <c:if test="${pedido.estadoDomicilio == 'PENDIENTE_COTIZACION' && !pedido.cancelado}">
          <div class="aviso-domicilio pendiente mb-4"><i class="bi bi-hourglass-split"></i>
            <div><strong>Tu pedido requiere una cotización especial de transporte.</strong>
              La bodega revisará la dirección y los materiales para confirmar el costo del domicilio. Te avisaremos aquí.
              <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/recoger" method="post" class="mt-2">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <button class="btn btn-sm btn-outline-secondary"><i class="bi bi-shop me-1"></i>Mejor lo recojo en la bodega</button>
              </form>
            </div>
          </div>
        </c:if>
        <c:if test="${pedido.estadoDomicilio == 'COTIZADO' && !pedido.cancelado}">
          <div class="card card-bodegazo p-4 mb-4 border-2" style="border-color: var(--bz-teja) !important;">
            <h5 class="fw-bold mb-2"><i class="bi bi-truck text-accent me-2"></i>Ya tenemos el valor de tu domicilio</h5>
            <p class="mb-1">El domicilio cuesta <strong class="fs-5"><fmt:formatNumber value="${pedido.costoDomicilio}" type="currency" currencySymbol="$" maxFractionDigits="0"/></strong>.
              Total del pedido: <strong><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></strong>.</p>
            <c:forEach var="cd" items="${cotizacionesDomicilio}"><c:if test="${cd.estado == 'COTIZADA' && not empty cd.notaBodega}"><p class="small text-muted mb-2"><c:out value="${cd.notaBodega}"/></p></c:if></c:forEach>
            <div class="d-flex gap-2 flex-wrap mt-2">
              <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/aceptar-domicilio" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <button class="btn btn-accent"><i class="bi bi-check-lg me-1"></i>Aceptar domicilio</button>
              </form>
              <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/recoger" method="post">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <button class="btn btn-outline-secondary"><i class="bi bi-shop me-1"></i>Prefiero recogerlo en la bodega</button>
              </form>
            </div>
          </div>
        </c:if>
        <c:if test="${pedido.pagable}">
          <c:choose>
            <c:when test="${pedido.metodoPago == 'BODEGA'}">
              <div class="card card-bodegazo p-4 mb-4 border-2" id="enviar-remision" style="border-color: #1f9d55 !important;">
                <h5 class="fw-bold mb-2"><i class="bi bi-whatsapp text-success me-2"></i>Envía tu remisión por WhatsApp</h5>
                <p class="small mb-3">Compraste por WhatsApp. Envía la remisión a la bodega y paga <strong><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></strong> por Nequi, consignación o directamente en la bodega. Cuando confirmemos el pago empezamos a preparar tu pedido.</p>
                <c:if test="${not empty cuentasPago}">
                  <div class="cuentas-pago small mb-3">
                    <div class="fw-semibold mb-1">Cuentas para pagar:</div>
                    <c:forEach var="cta" items="${cuentasPago}"><div><i class="bi bi-bank me-1 text-accent"></i><c:out value="${cta}"/></div></c:forEach>
                  </div>
                </c:if>
                <c:if test="${empty cuentasPago}">
                  <p class="small text-muted mb-3">La bodega te responderá por WhatsApp con el Nequi o la cuenta para consignar.</p>
                </c:if>
                <div class="d-grid gap-2">
                  <a href="<c:out value='${whatsappRemision}'/>" target="_blank" rel="noopener" class="btn btn-success btn-lg"
                     data-remision-wa data-pdf="${pageContext.request.contextPath}/pedidos/${pedido.id}/remision.pdf" data-nombre="remision-${pedido.numero}.pdf">
                    <i class="bi bi-whatsapp me-1"></i> Descargar y enviar remisión por WhatsApp
                  </a>
                  <button type="button" class="btn btn-outline-success d-none" data-remision-compartir
                          data-pdf="${pageContext.request.contextPath}/pedidos/${pedido.id}/remision.pdf" data-nombre="remision-${pedido.numero}.pdf"
                          data-texto="<c:out value='${textoRemision}'/>">
                    <i class="bi bi-paperclip me-1"></i> Adjuntar el PDF en WhatsApp (celular)
                  </button>
                </div>
                <div class="small text-muted mt-2">Se abre el chat de la bodega (<c:out value="${whatsappNumero}"/>) con tu pedido y el enlace de la remisión; el PDF también queda en tus descargas. Después envía el comprobante de pago por el mismo chat.</div>
                <c:if test="${pagoEnLineaDisponible}">
                  <hr>
                  <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/pagar-wompi" method="post">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    <button class="btn btn-outline-accent w-100"><i class="bi bi-globe2 me-1"></i>Prefiero comprar por Internet · <fmt:formatNumber value="${totalEnLinea}" type="currency" currencySymbol="$" maxFractionDigits="0"/></button>
                  </form>
                </c:if>
              </div>
            </c:when>
            <c:otherwise>
              <div class="card card-bodegazo p-4 mb-4">
                <h5 class="fw-bold mb-3"><i class="bi bi-wallet2 text-accent me-2"></i>¿Cómo quieres comprar?</h5>
                <div class="row g-3">
                  <div class="col-md-6">
                    <div class="fw-bold mb-1"><i class="bi bi-globe2 text-accent me-1"></i>Por Internet</div>
                    <c:choose>
                      <c:when test="${pagoEnLineaDisponible}">
                        <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/pagar-wompi" method="post">
                          <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                          <button class="btn btn-accent w-100"><i class="bi bi-lock-fill me-1"></i>Pagar en línea · <fmt:formatNumber value="${totalEnLinea}" type="currency" currencySymbol="$" maxFractionDigits="0"/></button>
                        </form>
                        <div class="small text-muted mt-1">Incluye el costo de la pasarela de pago. Sigues tu pedido aquí mismo.</div>
                      </c:when>
                      <c:otherwise>
                        <button type="button" class="btn btn-accent w-100" disabled><i class="bi bi-clock me-1"></i>Disponible muy pronto</button>
                      </c:otherwise>
                    </c:choose>
                  </div>
                  <div class="col-md-6">
                    <div class="fw-bold mb-1"><i class="bi bi-whatsapp text-success me-1"></i>Por WhatsApp</div>
                    <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/pagar-bodega" method="post">
                      <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                      <button class="btn btn-success w-100"><i class="bi bi-whatsapp me-1"></i>Comprar por WhatsApp · <fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></button>
                    </form>
                    <div class="small text-muted mt-1">Sin recargo. Nequi, consignación o en la bodega.</div>
                  </div>
                </div>
              </div>
            </c:otherwise>
          </c:choose>
        </c:if>

        <div class="card card-bodegazo p-0 overflow-hidden mb-4">
          <div class="px-3 pt-3 pb-1 fw-bold">Productos</div>
          <c:forEach var="d" items="${pedido.cotizacion.detalles}">
            <div class="item-compra">
              <span class="foto">
                <c:choose>
                  <c:when test="${not empty d.producto.imagenPrincipal}"><img src="<c:out value='${d.producto.imagenPrincipal}'/>" alt="" loading="lazy"></c:when>
                  <c:otherwise><i class="bi bi-box-seam"></i></c:otherwise>
                </c:choose>
              </span>
              <div class="info">
                <div class="nombre"><c:out value="${d.producto.nombre}"/></div>
                <div class="meta"><fmt:formatNumber value="${d.cantidad}" maxFractionDigits="2"/> × <fmt:formatNumber value="${d.precioUnitario}" type="currency" currencySymbol="$" maxFractionDigits="0"/></div>
              </div>
              <div class="valor"><fmt:formatNumber value="${d.subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></div>
            </div>
          </c:forEach>
        </div>

        <div class="card card-bodegazo p-4 mb-4">
          <h6 class="fw-bold mb-3">Historial</h6>
          <ul class="historial">
            <c:forEach var="h" items="${pedido.historial}">
              <li><div class="fw-semibold"><c:out value="${h.estadoNuevoTexto}"/></div>
                <c:if test="${not empty h.nota}"><div class="small"><c:out value="${h.nota}"/></div></c:if>
                <div class="fecha"><c:out value="${h.fechaTexto}"/></div></li>
            </c:forEach>
          </ul>
        </div>
      </div>

      <div class="col-lg-5">
        <div class="card card-bodegazo p-4 mb-3">
          <div class="d-flex justify-content-between mb-1"><span>Valor de los productos</span><span><fmt:formatNumber value="${pedido.subtotalProductos}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span></div>
          <div class="d-flex justify-content-between mb-2"><span>Valor del domicilio</span>
            <span><c:choose>
              <c:when test="${pedido.estadoDomicilio == 'PENDIENTE_COTIZACION'}"><span class="badge-estado p-PENDIENTE">Por cotizar</span></c:when>
              <c:otherwise><fmt:formatNumber value="${pedido.costoDomicilio}" type="currency" currencySymbol="$" maxFractionDigits="0"/></c:otherwise>
            </c:choose></span></div>
          <div class="total-caja">
            <div class="rotulo"><c:out value="${pedido.pagado ? 'Total pagado' : 'Total'}"/></div>
            <div class="monto"><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></div>
            <div class="detalle mt-1">Método de pago: <c:out value="${pedido.metodoPagoTexto}"/> · <span class="badge-estado p-${pedido.estadoPago}"><c:out value="${pedido.estadoPagoTexto}"/></span></div>
          </div>
          <c:forEach var="pg" items="${pagos}" end="0">
            <c:if test="${pg.estado == 'APPROVED'}"><div class="small text-muted mt-2">Pagado en línea: <fmt:formatNumber value="${pg.montoCentavos / 100}" type="currency" currencySymbol="$" maxFractionDigits="0"/> (incluye el costo de la pasarela).</div></c:if>
            <c:if test="${pg.estado == 'PENDING'}"><div class="small text-muted mt-2"><i class="bi bi-hourglass me-1"></i>Hay un pago en línea en proceso. Se confirma solo cuando Wompi nos avise.</div></c:if>
          </c:forEach>
        </div>

        <div class="card card-bodegazo p-4 mb-3">
          <h6 class="fw-bold mb-2"><i class="bi bi-geo-alt-fill text-accent me-1"></i>Entrega</h6>
          <c:choose>
            <c:when test="${pedido.recogeEnBodega}"><p class="mb-0">Recoges en la bodega: <c:out value="${empresaDireccion}"/></p></c:when>
            <c:otherwise>
              <p class="mb-1"><c:out value="${pedido.direccion.direccionCompleta}"/></p>
              <c:if test="${not empty pedido.direccion.indicaciones}"><p class="small text-muted mb-0"><c:out value="${pedido.direccion.indicaciones}"/></p></c:if>
            </c:otherwise>
          </c:choose>
          <p class="small text-muted mb-0 mt-2"><c:out value="${pedido.direccion.nombreContacto}"/> · <c:out value="${pedido.direccion.celular}"/></p>
        </div>

        <c:if test="${(pedido.estado == 'RECIBIDO' || pedido.estado == 'PAGO_PENDIENTE') && pedido.estadoPago == 'PENDIENTE'}">
          <form action="${pageContext.request.contextPath}/pedidos/${pedido.id}/cancelar" method="post" onsubmit="return confirm('¿Seguro que quieres cancelar este pedido?');">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            <button class="btn btn-link text-danger p-0"><i class="bi bi-x-circle me-1"></i>Cancelar pedido</button>
          </form>
        </c:if>
        <a href="https://wa.me/57${empresaWhatsapp}?text=${pedido.numero}" target="_blank" rel="noopener" class="btn btn-sm btn-whatsapp mt-3"><i class="bi bi-whatsapp me-1"></i>¿Dudas? Escríbenos</a>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
<script src="${pageContext.request.contextPath}/js/remision.js"></script>
