<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <div class="container py-5">

    <nav aria-label="breadcrumb" class="mb-4">
      <ol class="breadcrumb mb-0">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/inicio"><i class="bi bi-house-door-fill me-1"></i>Inicio</a></li>
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/productos">Productos</a></li>
        <li class="breadcrumb-item active" aria-current="page"><c:out value="${producto.nombre}"/></li>
      </ol>
    </nav>

    <c:if test="${not empty mensaje}">
      <div class="alert alert-success d-flex flex-wrap align-items-center justify-content-between gap-2" role="alert">
        <span><i class="bi bi-check-circle-fill me-2"></i><c:out value="${mensaje}"/></span>
        <a href="${pageContext.request.contextPath}/cotizaciones/carrito" class="btn btn-sm btn-accent"><i class="bi bi-cart-fill me-1"></i>Ver carrito</a>
      </div>
    </c:if>

    <div class="row g-4 g-lg-5">
      <div class="col-lg-6">
        <c:choose>
          <c:when test="${fn:length(producto.galeria) >= 2}">
            <div id="visor360" class="galeria-principal" style="cursor: grab;">
              <img id="imagen360" src="${producto.galeria[0]}" class="img-fluid w-100" alt="${fn:escapeXml(producto.nombre)} — vista 360°" draggable="false">
              <span class="galeria-badge">
                <i class="bi bi-arrow-repeat me-1"></i> Arrastra para girar
              </span>
            </div>
            <script>
              (function () {
                var fotos = [
                  <c:forEach var="img" items="${producto.galeria}" varStatus="s">'${img}'<c:if test="${!s.last}">,</c:if></c:forEach>
                ];
                var visor = document.getElementById('visor360');
                var imagen = document.getElementById('imagen360');
                var indiceActual = 0;
                var arrastrando = false;
                var xInicial = 0;
                var PIXELES_POR_FRAME = 12; // sensibilidad del arrastre

                function mostrarFrame(indice) {
                  indiceActual = ((indice % fotos.length) + fotos.length) % fotos.length;
                  imagen.src = fotos[indiceActual];
                }

                function empezar(x) {
                  arrastrando = true;
                  xInicial = x;
                  visor.style.cursor = 'grabbing';
                }
                function mover(x) {
                  if (!arrastrando) return;
                  var delta = x - xInicial;
                  if (Math.abs(delta) >= PIXELES_POR_FRAME) {
                    var pasos = Math.trunc(delta / PIXELES_POR_FRAME);
                    mostrarFrame(indiceActual - pasos); // arrastrar a la derecha gira "hacia atrás", como en la mayoría de visores 360
                    xInicial = x;
                  }
                }
                function terminar() {
                  arrastrando = false;
                  visor.style.cursor = 'grab';
                }

                visor.addEventListener('mousedown', function (e) { empezar(e.clientX); });
                window.addEventListener('mousemove', function (e) { mover(e.clientX); });
                window.addEventListener('mouseup', terminar);

                visor.addEventListener('touchstart', function (e) { empezar(e.touches[0].clientX); }, {passive: true});
                visor.addEventListener('touchmove', function (e) { mover(e.touches[0].clientX); }, {passive: true});
                visor.addEventListener('touchend', terminar);
              })();
            </script>
          </c:when>
          <c:when test="${not empty producto.imagenPrincipal}">
            <div class="galeria-principal zoom">
              <img src="${producto.imagenPrincipal}" class="img-fluid" alt="${fn:escapeXml(producto.nombre)}">
            </div>
          </c:when>
          <c:otherwise>
            <div class="galeria-principal">
              <div class="sin-imagen"><i class="bi bi-image"></i><span>Imagen no disponible</span></div>
            </div>
          </c:otherwise>
        </c:choose>

        <c:if test="${fn:length(producto.galeria) < 2 && not empty producto.galeria}">
          <div class="row g-2 mt-2 galeria-miniaturas">
            <c:forEach var="img" items="${producto.galeria}">
              <div class="col-3">
                <img src="${img}" class="img-fluid rounded" alt="Galería">
              </div>
            </c:forEach>
          </div>
        </c:if>
      </div>

      <div class="col-lg-6">
       <div class="detalle-info">
        <div class="d-flex flex-wrap gap-2">
          <c:if test="${not empty producto.categoriaNombre}">
            <span class="chip chip-teja"><i class="bi bi-tag-fill"></i><c:out value="${producto.categoriaNombre}"/></span>
          </c:if>
          <c:if test="${not empty producto.marcaNombre}">
            <span class="chip"><i class="bi bi-award-fill text-accent"></i><c:out value="${producto.marcaNombre}"/></span>
          </c:if>
        </div>
        <h1 class="fw-bold"><c:out value="${producto.nombre}"/></h1>
        <p class="text-muted small mb-4"><i class="bi bi-upc-scan me-1"></i>Código: <c:out value="${producto.codigo}"/> &middot; Categoría: <c:out value="${producto.categoriaNombre}"/></p>

        <div class="precio-bloque">
          <h2 class="precio">
            <fmt:formatNumber value="${producto.precioVenta}" type="currency" currencySymbol="$"/>
            <small>/ <c:out value="${producto.unidadMedida}"/></small>
          </h2>
          <c:choose>
            <c:when test="${producto.disponible}">
              <span class="estado-stock ok"><span class="latido"></span>Disponible</span>
            </c:when>
            <c:otherwise>
              <span class="estado-stock agotado"><i class="bi bi-x-circle-fill"></i>Agotado</span>
            </c:otherwise>
          </c:choose>
        </div>

        <p class="detalle-descripcion"><c:out value="${producto.descripcion}"/></p>

        <c:if test="${not empty producto.largoM}">
          <ul class="ficha-specs">
            <li><i class="bi bi-arrows-expand"></i>Largo: <strong><c:out value="${producto.largoM}"/> m</strong> &middot; Ancho: <strong><c:out value="${producto.anchoM}"/> m</strong></li>
          </ul>
        </c:if>

        <div class="acciones-compra">
          <sec:authorize access="hasRole('EMPLEADO')">
            <c:if test="${producto.tipoProducto == 'TEJA_UPVC'}">
              <a href="${pageContext.request.contextPath}/calculadora-tejas" class="btn btn-accent">
                <i class="bi bi-calculator-fill me-1"></i> Calcular cantidad necesaria
              </a>
            </c:if>
            <c:if test="${producto.tipoProducto == 'IMPERMEABILIZANTE'}">
              <a href="${pageContext.request.contextPath}/calculadora-mantos" class="btn btn-accent">
                <i class="bi bi-calculator-fill me-1"></i> Calcular cantidad necesaria
              </a>
            </c:if>
          </sec:authorize>
          <sec:authorize access="isAuthenticated()">
            <form action="${pageContext.request.contextPath}/cotizaciones/carrito/agregar" method="post" class="d-flex gap-2">
              <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
              <input type="hidden" name="productoId" value="${producto.id}">
              <input type="number" name="cantidad" value="1" min="1" step="1" class="form-control cantidad-input" aria-label="Cantidad">
              <button type="submit" class="btn btn-outline-accent">
                <i class="bi bi-cart-plus-fill me-1"></i> Agregar a cotización
              </button>
            </form>
          </sec:authorize>
          <sec:authorize access="!isAuthenticated()">
            <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-accent">
              <i class="bi bi-box-arrow-in-right me-1"></i> Inicia sesión para cotizar
            </a>
          </sec:authorize>
        </div>

        <c:if test="${not empty producto.fichaTecnicaPdf}">
          <a href="${producto.fichaTecnicaPdf}" class="enlace-ficha" target="_blank" rel="noopener">
            <i class="bi bi-file-earmark-pdf-fill"></i> Descargar ficha técnica (PDF)
          </a>
        </c:if>
       </div>
      </div>
    </div>
  </div>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
