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
        <span class="eyebrow">Tu cuenta</span>
        <h1 class="fw-bold mt-2 mb-0"><i class="bi bi-bag-check-fill text-accent me-2"></i>Mis pedidos</h1>
      </div>
      <a href="${pageContext.request.contextPath}/productos" class="btn btn-outline-accent"><i class="bi bi-grid me-1"></i>Seguir comprando</a>
    </div>

    <c:choose>
      <c:when test="${empty pedidos}">
        <div class="estado-vacio">
          <span class="icono-vacio"><i class="bi bi-bag"></i></span>
          <h3>Aún no tienes pedidos</h3>
          <p class="mb-4">Agrega productos al carrito y pulsa "Comprar".</p>
          <a href="${pageContext.request.contextPath}/productos" class="btn btn-accent">Ver catálogo <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
      </c:when>
      <c:otherwise>
        <div class="row g-3">
          <c:forEach var="p" items="${pedidos}">
            <div class="col-md-6 col-xl-4">
              <a class="pedido-tarjeta" href="${pageContext.request.contextPath}/pedidos/${p.id}">
                <div class="card card-bodegazo p-4 h-100">
                  <div class="d-flex justify-content-between align-items-start mb-2">
                    <div>
                      <div class="fw-bold fs-5"><c:out value="${p.numero}"/></div>
                      <div class="small text-muted"><c:out value="${p.fechaTexto}"/></div>
                    </div>
                    <span class="badge-estado e-${p.estado}"><c:out value="${p.estadoTexto}"/></span>
                  </div>
                  <div class="small text-muted mb-2">
                    <c:forEach var="d" items="${p.cotizacion.detalles}" varStatus="st">
                      <fmt:formatNumber value="${d.cantidad}" maxFractionDigits="2"/> × <c:out value="${d.producto.nombre}"/><c:if test="${!st.last}">, </c:if>
                    </c:forEach>
                  </div>
                  <div class="d-flex justify-content-between align-items-center mt-auto">
                    <span class="small">
                      <c:choose>
                        <c:when test="${p.estadoDomicilio == 'PENDIENTE_COTIZACION'}"><i class="bi bi-hourglass-split me-1"></i>Domicilio por cotizar</c:when>
                        <c:when test="${p.estadoDomicilio == 'COTIZADO'}"><strong class="text-accent"><i class="bi bi-bell-fill me-1"></i>Acepta el valor del domicilio</strong></c:when>
                        <c:when test="${p.pagable}"><strong class="text-accent"><i class="bi bi-credit-card me-1"></i>Pendiente de pago</strong></c:when>
                        <c:otherwise><span class="badge-estado p-${p.estadoPago}"><c:out value="${p.estadoPagoTexto}"/></span></c:otherwise>
                      </c:choose>
                    </span>
                    <span class="fw-bold"><fmt:formatNumber value="${p.total}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span>
                  </div>
                </div>
              </a>
            </div>
          </c:forEach>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
