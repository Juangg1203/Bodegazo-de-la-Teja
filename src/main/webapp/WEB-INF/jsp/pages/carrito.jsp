<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <div class="mb-4">
      <span class="eyebrow">Tu compra</span>
      <h1 class="fw-bold mt-2 mb-1"><i class="bi bi-cart-fill text-accent me-2"></i>Carrito</h1>
      <p class="text-muted mb-0">Revisa tus productos y cantidades. Los precios son los del catálogo y el total se calcula solo.</p>
    </div>

    <c:if test="${not empty mensaje}">
      <div class="alert alert-success alert-dismissible fade show" role="alert">
        <i class="bi bi-check-circle-fill me-2"></i><c:out value="${mensaje}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      </div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-2"></i><c:out value="${error}"/></div>
    </c:if>

    <c:choose>
      <c:when test="${empty carrito}">
        <div class="estado-vacio">
          <span class="icono-vacio"><i class="bi bi-cart-x"></i></span>
          <h3>Tu carrito está vacío</h3>
          <p class="mb-4">Aún no has agregado productos a tu cotización.</p>
          <a href="${pageContext.request.contextPath}/productos" class="btn btn-accent">Ver catálogo <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
      </c:when>
      <c:otherwise>
        <div class="row g-4 align-items-start">
        <div class="col-lg-8">
        <div class="card card-bodegazo p-0 overflow-hidden mb-4">
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead class="table-light">
                <tr>
                  <th>Producto</th>
                  <th class="text-end">Precio unitario</th>
                  <th class="text-end">Cantidad</th>
                  <th class="text-end">Subtotal</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                <c:forEach var="item" items="${carrito}">
                  <tr>
                    <td>
                      <span class="fw-bold"><c:out value="${item.nombre}"/></span>
                      <div class="text-muted small"><code><c:out value="${item.codigo}"/></code></div>
                    </td>
                    <td class="text-end"><fmt:formatNumber value="${item.precioUnitario}" type="currency" currencySymbol="$"/></td>
                    <td class="text-end">
                      <form action="${pageContext.request.contextPath}/cotizaciones/carrito/cantidad/${item.productoId}" method="post" class="d-inline-flex gap-1 justify-content-end">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        <input type="number" name="cantidad" value="<fmt:formatNumber value='${item.cantidad}' groupingUsed='false' maxFractionDigits='2'/>" min="1" step="1" class="form-control form-control-sm text-end" style="width: 80px;" aria-label="Cantidad" onchange="this.form.submit()">
                        <noscript><button type="submit" class="btn btn-sm btn-outline-secondary">OK</button></noscript>
                      </form>
                    </td>
                    <td class="text-end fw-bold"><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="$"/></td>
                    <td class="text-end">
                      <form action="${pageContext.request.contextPath}/cotizaciones/carrito/quitar/${item.productoId}" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        <button type="submit" class="btn btn-sm btn-outline-danger" title="Quitar del carrito" aria-label="Quitar del carrito"><i class="bi bi-trash-fill"></i></button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </div>

        </div>
        <div class="col-lg-4">
        <div class="resumen-total">
        <div class="total-caja mb-3">
          <div class="rotulo">Total</div>
          <div class="monto"><fmt:formatNumber value="${totalCarrito}" type="currency" currencySymbol="$"/></div>
          <div class="detalle mt-1"><i class="bi bi-info-circle me-1"></i>IVA incluido · <c:out value="${fn:length(carrito)}"/> producto(s)</div>
        </div>

        <div class="card card-bodegazo p-4">
          <h5 class="fw-bold mb-3"><i class="bi bi-bag-check-fill text-accent me-2"></i>Finalizar pedido</h5>
          <form action="${pageContext.request.contextPath}/cotizaciones/confirmar" method="post">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

            <c:choose>
              <c:when test="${esPersonal}">
                <div class="mb-3">
                  <label class="form-label fw-semibold">Cliente</label>
                  <select class="form-select" name="clienteId" required>
                    <option value="">Selecciona un cliente...</option>
                    <c:forEach var="cli" items="${clientes}">
                      <option value="${cli.id}"><c:out value="${cli.nombre} ${cli.apellido} — ${cli.numeroDocumento}"/></option>
                    </c:forEach>
                  </select>
                </div>
              </c:when>
              <c:otherwise>
                <c:choose>
                  <c:when test="${not empty miCliente}">
                    <input type="hidden" name="clienteId" value="${miCliente.id}">
                    <p class="text-muted small">Esta cotización quedará a tu nombre: <strong><c:out value="${miCliente.nombre} ${miCliente.apellido}"/></strong></p>
                  </c:when>
                  <c:otherwise>
                    <div class="alert alert-warning small mb-0">
                      Tu cuenta aún no tiene un registro de cliente asociado. Contáctanos para completarlo antes de confirmar tu cotización.
                    </div>
                  </c:otherwise>
                </c:choose>
              </c:otherwise>
            </c:choose>

            <c:choose>
              <c:when test="${!esPersonal}">
                <p class="fw-semibold mb-2">¿Cómo quieres pagar?</p>

                <c:if test="${pagoEnLineaDisponible}">
                  <div class="border rounded p-3 mb-3">
                    <div class="fw-bold mb-1"><i class="bi bi-credit-card-fill text-accent me-1"></i>Pagar en línea ahora</div>
                    <div class="small text-muted mb-2">Tarjeta, PSE, Nequi o Bancolombia. Los precios en línea incluyen el costo de la pasarela de pago.</div>
                    <c:forEach var="item" items="${carrito}">
                      <div class="d-flex justify-content-between small">
                        <span class="text-truncate me-2"><c:out value="${item.cantidad}"/> × <c:out value="${item.nombre}"/></span>
                        <span><fmt:formatNumber value="${item.subtotalEnLinea}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span>
                      </div>
                    </c:forEach>
                    <div class="d-flex justify-content-between fw-bold mt-1 mb-2"><span>Total en línea</span><span><fmt:formatNumber value="${totalEnLinea}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span></div>
                    <button type="submit" name="pagarAhora" value="true" class="btn btn-accent w-100" ${empty miCliente ? 'disabled' : ''}>
                      <i class="bi bi-lock-fill me-1"></i> Pagar en línea con Wompi
                    </button>
                  </div>
                </c:if>

                <div class="border rounded p-3">
                  <div class="fw-bold mb-1"><i class="bi bi-whatsapp text-success me-1"></i>Enviar cotización por WhatsApp</div>
                  <div class="small text-muted mb-2">Te atendemos por WhatsApp y pagas en la tienda o por transferencia, sin recargo.</div>
                  <div class="d-flex justify-content-between fw-bold mb-2"><span>Total</span><span><fmt:formatNumber value="${totalCarrito}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span></div>
                  <button type="submit" name="enviarWhatsapp" value="true" class="btn btn-success w-100" ${empty miCliente ? 'disabled' : ''}>
                    <i class="bi bi-whatsapp me-1"></i> Enviar por WhatsApp
                  </button>
                </div>
              </c:when>
              <c:otherwise>
                <button type="submit" class="btn btn-accent btn-lg w-100 mt-2">
                  <i class="bi bi-check-circle-fill me-1"></i> Confirmar cotización
                </button>
              </c:otherwise>
            </c:choose>
          </form>
        </div>
        </div>
        </div>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
