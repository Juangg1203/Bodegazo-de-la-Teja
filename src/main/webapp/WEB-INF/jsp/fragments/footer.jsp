<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<footer class="bodegazo-footer mt-auto pt-5">
  <div class="container pt-3">
    <div class="row gy-5">
      <div class="col-lg-4 col-md-12">
        <span class="footer-marca-chip mb-3">
          <img src="${pageContext.request.contextPath}/images/logo-bodegazo.png" alt="Bodegazo de la Teja" height="52">
        </span>
        <p class="small text-light-50 mb-4" style="max-width: 340px;">Impermeabilizaciones y tejas UPVC de calidad para tu proyecto, desde la venta hasta el asesoramiento técnico.</p>
        <a href="https://wa.me/57${empresaWhatsapp}" target="_blank" rel="noopener" class="btn btn-sm btn-whatsapp">
          <i class="bi bi-whatsapp me-1"></i> Escríbenos por WhatsApp
        </a>
      </div>
      <div class="col-6 col-md-4 col-lg-2">
        <h6 class="fw-bold mb-3">Enlaces</h6>
        <ul class="list-unstyled small footer-links">
          <li><a href="${pageContext.request.contextPath}/inicio">Inicio</a></li>
          <sec:authorize access="!isAuthenticated() or hasRole('CLIENTE')">
            <li><a href="${pageContext.request.contextPath}/nosotros">Nosotros</a></li>
            <li><a href="${pageContext.request.contextPath}/contacto">Contacto</a></li>
          </sec:authorize>
        </ul>
      </div>
      <div class="col-6 col-md-4 col-lg-3">
        <h6 class="fw-bold mb-3">Productos</h6>
        <ul class="list-unstyled small footer-links">
          <li><a href="${pageContext.request.contextPath}/impermeabilizantes">Impermeabilizantes</a></li>
          <li><a href="${pageContext.request.contextPath}/tejas-upvc">Tejas UPVC</a></li>
          <sec:authorize access="hasRole('EMPLEADO')">
            <li><a href="${pageContext.request.contextPath}/calculadora-mantos">Calculadora de Mantos</a></li>
            <li><a href="${pageContext.request.contextPath}/calculadora-tejas">Calculadora de Tejas</a></li>
          </sec:authorize>
        </ul>
      </div>
      <div class="col-md-4 col-lg-3">
        <h6 class="fw-bold mb-3">Contáctanos</h6>
        <ul class="list-unstyled small footer-contacto">
          <li>
            <span class="ico"><i class="bi bi-whatsapp"></i></span>
            <a href="https://wa.me/57${empresaWhatsapp}" target="_blank" rel="noopener">
              <c:out value="${empresaWhatsapp}"/>
            </a>
          </li>
          <li>
            <span class="ico"><i class="bi bi-envelope-fill"></i></span>
            <a href="mailto:${empresaCorreo}"><c:out value="${empresaCorreo}"/></a>
          </li>
          <li>
            <span class="ico"><i class="bi bi-geo-alt-fill"></i></span>
            <span class="text-light-50"><c:out value="${empresaDireccion}"/></span>
          </li>
          <li>
            <span class="ico"><i class="bi bi-telephone-fill"></i></span>
            <a href="tel:+57${empresaTelefono}"><c:out value="${empresaTelefono}"/></a>
          </li>
        </ul>
      </div>
    </div>
    <div class="footer-legal border-top border-light-50 mt-5 py-4 d-flex flex-column flex-md-row justify-content-between align-items-center gap-3">
      <p class="small mb-0 text-light-50">&copy; 2026 Bodegazo de la Teja. Todos los derechos reservados.</p>
      <div class="d-flex align-items-center gap-2">
        <span class="small text-light-50">Nuestra línea de impermeabilizantes:</span>
        <span class="footer-marca-chip">
          <img src="${pageContext.request.contextPath}/images/logo-bodegon-manto.png" alt="El Bodegón del Manto" height="32">
        </span>
      </div>
    </div>
  </div>
</footer>
<%-- Carrito flotante: aparece abajo a la derecha solo cuando hay productos
     en la cotización (en lugar de estar fijo en la barra de arriba). --%>
<sec:authorize access="isAuthenticated() and !hasRole('ADMINISTRADOR')">
  <c:if test="${not empty sessionScope.carritoCotizacion and pageContext.request.requestURI.indexOf('/carrito') lt 0 and pageContext.request.requestURI.indexOf('/pedido') lt 0}">
    <a href="${pageContext.request.contextPath}/cotizaciones/carrito" class="carrito-flotante" aria-label="Ver carrito de cotización">
      <i class="bi bi-cart-fill"></i>
      <c:set var="totalFlotante" value="${0}"/>
      <c:forEach var="it" items="${sessionScope.carritoCotizacion}">
        <c:set var="totalFlotante" value="${totalFlotante + it.subtotal}"/>
      </c:forEach>
      <span>Carrito · <fmt:formatNumber value="${totalFlotante}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span>
      <span class="carrito-cuenta"><c:out value="${fn:length(sessionScope.carritoCotizacion)}"/></span>
    </a>
  </c:if>
</sec:authorize>
<button type="button" class="btn-arriba" id="btnArriba" aria-label="Volver arriba"><i class="bi bi-arrow-up"></i></button>
