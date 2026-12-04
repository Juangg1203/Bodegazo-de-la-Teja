<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <section class="hero-section">
    <div class="container text-center">
      <c:if test="${not empty logoSeccion}">
        <span class="hero-logo">
          <img src="${pageContext.request.contextPath}${logoSeccion}" alt="${subtituloSeccion}" width="200" style="height:auto;">
        </span>
      </c:if>
      <h1 class="mb-2"><c:out value="${tituloSeccion}"/></h1>
      <c:if test="${not empty subtituloSeccion}">
        <p class="mb-2 opacity-75"><c:out value="${subtituloSeccion}"/></p>
      </c:if>
      <p class="lead mb-0">Encuentra el producto ideal para tu proyecto.</p>

      <form class="buscador glass" method="get" role="search">
        <i class="bi bi-search" aria-hidden="true"></i>
        <input type="text" name="buscar" placeholder="Buscar por nombre..." value="${fn:escapeXml(buscar)}" aria-label="Buscar productos por nombre">
        <button class="btn btn-accent" type="submit"><i class="bi bi-search d-sm-none"></i><span class="txt">Buscar</span></button>
      </form>
    </div>
  </section>

  <section class="section pt-5">
    <div class="container">

      <c:choose>
        <c:when test="${empty productos.content}">
          <div class="estado-vacio">
            <span class="icono-vacio"><i class="bi bi-box-seam"></i></span>
            <h3>Sin resultados</h3>
            <p class="mb-4">No encontramos productos con ese criterio de búsqueda.</p>
            <c:if test="${not empty buscar}">
              <a href="?" class="btn btn-outline-accent"><i class="bi bi-x-circle me-1"></i> Limpiar búsqueda</a>
            </c:if>
          </div>
        </c:when>
        <c:otherwise>
          <div class="catalogo-barra">
            <div class="conteo">
              <i class="bi bi-grid-3x3-gap-fill text-accent me-1"></i>
              <strong><c:out value="${productos.totalElements}"/></strong> producto(s)
              <c:if test="${not empty buscar}">
                para <span class="chip chip-teja ms-1">“<c:out value="${buscar}"/>”</span>
              </c:if>
            </div>
            <c:if test="${not empty buscar}">
              <a href="?" class="btn btn-sm btn-outline-secondary"><i class="bi bi-x-lg me-1"></i>Limpiar</a>
            </c:if>
          </div>

          <div class="row g-4">
            <c:forEach var="producto" items="${productos.content}">
              <div class="col-sm-6 col-lg-4 col-xl-3">
                <article class="card card-bodegazo card-hover producto-card">
                  <a href="${pageContext.request.contextPath}/productos/${producto.id}" class="producto-media carga-img" tabindex="-1" aria-hidden="true">
                    <c:choose>
                      <c:when test="${not empty producto.imagenPrincipal}">
                        <img src="${producto.imagenPrincipal}" alt="${fn:escapeXml(producto.nombre)}" loading="lazy" decoding="async" data-carga>
                      </c:when>
                      <c:otherwise>
                        <span class="sin-imagen"><i class="bi bi-image"></i><span>Imagen no disponible</span></span>
                      </c:otherwise>
                    </c:choose>
                    <span class="producto-etiquetas">
                      <c:choose>
                        <c:when test="${not empty producto.marcaNombre}">
                          <span class="etiqueta etiqueta-marca"><c:out value="${producto.marcaNombre}"/></span>
                        </c:when>
                        <c:otherwise><span></span></c:otherwise>
                      </c:choose>
                      <c:choose>
                        <c:when test="${producto.disponible}">
                          <span class="etiqueta etiqueta-ok"><span class="punto"></span>Disponible</span>
                        </c:when>
                        <c:otherwise>
                          <span class="etiqueta etiqueta-agotado"><span class="punto"></span>Agotado</span>
                        </c:otherwise>
                      </c:choose>
                    </span>
                  </a>
                  <div class="producto-body">
                    <h2 class="producto-nombre">
                      <a href="${pageContext.request.contextPath}/productos/${producto.id}"><c:out value="${producto.nombre}"/></a>
                    </h2>
                    <div class="producto-pie">
                      <div class="producto-precio">
                        <small>Precio</small>
                        <strong><fmt:formatNumber value="${producto.precioVenta}" type="currency" currencySymbol="$"/></strong>
                      </div>
                      <a href="${pageContext.request.contextPath}/productos/${producto.id}" class="producto-ir" aria-label="Ver detalle de ${fn:escapeXml(producto.nombre)}" title="Ver detalle">
                        <i class="bi bi-arrow-right"></i>
                      </a>
                    </div>
                  </div>
                </article>
              </div>
            </c:forEach>
          </div>

          <c:if test="${productos.totalPages > 1}">
            <nav class="mt-5" aria-label="Paginación de productos">
              <ul class="pagination justify-content-center">
                <c:forEach begin="0" end="${productos.totalPages - 1}" var="i">
                  <li class="page-item ${i == productos.number ? 'active' : ''}">
                    <a class="page-link"
                       href="?pagina=${i}<c:if test="${not empty buscar}">&buscar=${fn:escapeXml(buscar)}</c:if>">
                       <c:out value="${i + 1}"/>
                    </a>
                  </li>
                </c:forEach>
              </ul>
            </nav>
          </c:if>
        </c:otherwise>
      </c:choose>

    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
