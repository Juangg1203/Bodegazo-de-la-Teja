<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<link rel="stylesheet" href="${pageContext.request.contextPath}/vendor/leaflet/leaflet.css">
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">
    <ol class="pasos-compra">
      <li class="hecho"><span class="num"><i class="bi bi-check"></i></span>Carrito</li>
      <li class="activo"><span class="num">2</span>Datos de entrega</li>
      <li><span class="num">3</span>Resumen y pago</li>
    </ol>
    <div class="mb-4">
      <span class="eyebrow">Finalizar compra</span>
      <h1 class="fw-bold mt-2 mb-1">¿A dónde llevamos tu pedido?</h1>
      <p class="text-muted mb-0">Con estos datos calculamos el domicilio. Si prefieres, lo recoges en la bodega sin costo.</p>
    </div>

    <c:if test="${not empty faltantes}">
      <div class="alert alert-warning"><i class="bi bi-exclamation-triangle-fill me-2"></i>
        No hay inventario suficiente de: <strong><c:out value="${fn:join(faltantes.toArray(), '; ')}"/></strong>.
        <a href="${pageContext.request.contextPath}/cotizaciones/carrito" class="alert-link">Ajusta las cantidades en el carrito</a>.
      </div>
    </c:if>

    <form:form modelAttribute="datos" action="${pageContext.request.contextPath}/pedidos/revisar" method="post" novalidate="novalidate">
    <div class="row g-4 align-items-start">
      <div class="col-lg-7">
        <div class="card card-bodegazo p-4 mb-4">
          <h5 class="fw-bold mb-3"><i class="bi bi-person-fill text-accent me-2"></i>Tus datos</h5>
          <div class="row g-3">
            <div class="col-12">
              <label class="form-label fw-semibold" for="nombreCompleto">Nombre completo</label>
              <form:input path="nombreCompleto" id="nombreCompleto" cssClass="form-control" cssErrorClass="form-control is-invalid" autocomplete="name" maxlength="150"/>
              <form:errors path="nombreCompleto" cssClass="invalid-feedback"/>
            </div>
            <div class="col-md-6">
              <label class="form-label fw-semibold" for="celular">Celular</label>
              <form:input path="celular" id="celular" type="tel" cssClass="form-control" cssErrorClass="form-control is-invalid" autocomplete="tel" maxlength="20" placeholder="300 123 4567"/>
              <form:errors path="celular" cssClass="invalid-feedback"/>
            </div>
            <div class="col-md-6">
              <label class="form-label fw-semibold" for="correo">Correo electrónico</label>
              <form:input path="correo" id="correo" type="email" cssClass="form-control" cssErrorClass="form-control is-invalid" autocomplete="email" maxlength="150"/>
              <form:errors path="correo" cssClass="invalid-feedback"/>
            </div>
          </div>
        </div>

        <div class="card card-bodegazo p-4 mb-4">
          <h5 class="fw-bold mb-3"><i class="bi bi-truck text-accent me-2"></i>¿Cómo lo quieres recibir?</h5>
          <div class="row g-3 mb-2">
            <div class="col-sm-6">
              <label class="opcion-tarjeta">
                <form:radiobutton path="tipoEntrega" value="DOMICILIO"/>
                <span class="titulo">Domicilio</span>
                <div class="desc">Te lo llevamos. El valor depende de la distancia, la zona y el tamaño del pedido.</div>
              </label>
            </div>
            <div class="col-sm-6">
              <label class="opcion-tarjeta">
                <form:radiobutton path="tipoEntrega" value="RECOGER"/>
                <span class="titulo">Recoger en la bodega</span>
                <div class="desc">Sin costo de domicilio. <c:out value="${empresaDireccion}"/></div>
              </label>
            </div>
          </div>

          <div id="bloqueDireccion" class="${datos.domicilio ? '' : 'd-none'}">
            <hr class="my-4">
            <div class="row g-3">
              <div class="col-md-6">
                <label class="form-label fw-semibold" for="departamento">Departamento</label>
                <form:input path="departamento" id="departamento" cssClass="form-control" cssErrorClass="form-control is-invalid" list="listaDepartamentos" maxlength="80"/>
                <datalist id="listaDepartamentos"><option value="Santander"><option value="Norte de Santander"><option value="Boyacá"><option value="Cesar"></datalist>
                <form:errors path="departamento" cssClass="invalid-feedback"/>
              </div>
              <div class="col-md-6">
                <label class="form-label fw-semibold" for="ciudad">Ciudad o municipio</label>
                <form:input path="ciudad" id="ciudad" cssClass="form-control" cssErrorClass="form-control is-invalid" list="listaCiudades" maxlength="80"/>
                <datalist id="listaCiudades"><option value="Bucaramanga"><option value="Floridablanca"><option value="Girón"><option value="Piedecuesta"><option value="Lebrija"></datalist>
                <form:errors path="ciudad" cssClass="invalid-feedback"/>
              </div>
              <div class="col-md-6">
                <label class="form-label fw-semibold" for="barrio">Barrio</label>
                <form:input path="barrio" id="barrio" cssClass="form-control" cssErrorClass="form-control is-invalid" maxlength="100"/>
                <form:errors path="barrio" cssClass="invalid-feedback"/>
              </div>
              <div class="col-md-6">
                <label class="form-label fw-semibold" for="direccion">Dirección exacta</label>
                <form:input path="direccion" id="direccion" cssClass="form-control" cssErrorClass="form-control is-invalid" autocomplete="street-address" maxlength="200" placeholder="Ej.: Calle 45 # 23-10"/>
                <form:errors path="direccion" cssClass="invalid-feedback"/>
              </div>
              <div class="col-12">
                <label class="form-label fw-semibold" for="complemento">Complemento <span class="text-muted fw-normal">(opcional)</span></label>
                <form:input path="complemento" id="complemento" cssClass="form-control" maxlength="150" placeholder="Apartamento, torre, casa, local..."/>
              </div>
              <div class="col-12">
                <label class="form-label fw-semibold" for="indicaciones">Indicaciones para el domiciliario <span class="text-muted fw-normal">(opcional)</span></label>
                <form:textarea path="indicaciones" id="indicaciones" cssClass="form-control" rows="2" maxlength="500" placeholder="Ej.: portón verde, timbrar dos veces, la calle es angosta..."/>
              </div>
            </div>

            <div class="mt-4">
              <div class="d-flex justify-content-between align-items-end flex-wrap gap-2 mb-2">
                <div>
                  <div class="fw-semibold">Marca tu ubicación en el mapa <span class="text-muted fw-normal">(opcional, recomendado)</span></div>
                  <div class="small text-muted">Toca el mapa donde queda la entrega. Así medimos la distancia desde la bodega.</div>
                </div>
                <div class="d-flex gap-2 flex-wrap">
                  <button type="button" class="btn btn-sm btn-outline-accent" id="btnBuscarMapa"><i class="bi bi-search me-1"></i>Buscar mi dirección</button>
                  <button type="button" class="btn btn-sm btn-outline-secondary" id="btnMiUbicacion"><i class="bi bi-crosshair me-1"></i>Usar mi ubicación</button>
                </div>
              </div>
              <div id="mapaEntrega" class="mapa-entrega" data-bodega-lat="<c:out value='${bodegaLat}'/>" data-bodega-lng="<c:out value='${bodegaLng}'/>"></div>
              <div class="d-flex justify-content-between mt-2 small">
                <span id="estadoUbicacion" class="text-muted">Sin ubicación marcada (es opcional).</span>
                <button type="button" class="btn btn-link btn-sm p-0" id="btnQuitarUbicacion">Quitar ubicación</button>
              </div>
              <form:hidden path="latitud" id="latitud"/>
              <form:hidden path="longitud" id="longitud"/>
            </div>
          </div>
        </div>
      </div>

      <div class="col-lg-5">
        <div class="resumen-total">
          <div class="card card-bodegazo p-0 overflow-hidden mb-3">
            <div class="px-3 pt-3 pb-1 fw-bold"><i class="bi bi-cart-fill text-accent me-1"></i>Tu carrito</div>
            <c:forEach var="item" items="${carrito}">
              <div class="item-compra">
                <span class="foto">
                  <c:choose>
                    <c:when test="${not empty imagenes[item.productoId]}"><img src="<c:out value='${imagenes[item.productoId]}'/>" alt="" loading="lazy"></c:when>
                    <c:otherwise><i class="bi bi-box-seam"></i></c:otherwise>
                  </c:choose>
                </span>
                <div class="info">
                  <div class="nombre"><c:out value="${item.nombre}"/></div>
                  <div class="meta"><fmt:formatNumber value="${item.cantidad}" maxFractionDigits="2"/> × <fmt:formatNumber value="${item.precioUnitario}" type="currency" currencySymbol="$" maxFractionDigits="0"/></div>
                </div>
                <div class="valor"><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></div>
              </div>
            </c:forEach>
            <div class="d-flex justify-content-between px-3 py-3 border-top fw-bold">
              <span>Subtotal productos</span><span><fmt:formatNumber value="${subtotal}" type="currency" currencySymbol="$" maxFractionDigits="0"/></span>
            </div>
          </div>
          <button type="submit" class="btn btn-accent btn-lg w-100" ${not empty faltantes ? 'disabled' : ''}>
            Calcular domicilio y continuar <i class="bi bi-arrow-right ms-1"></i>
          </button>
          <a href="${pageContext.request.contextPath}/cotizaciones/carrito" class="btn btn-link w-100 mt-1">Volver al carrito</a>
        </div>
      </div>
    </div>
    </form:form>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<script src="${pageContext.request.contextPath}/vendor/leaflet/leaflet.js"></script>
<script src="${pageContext.request.contextPath}/js/pedido-mapa.js"></script>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
