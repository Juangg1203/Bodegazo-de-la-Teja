<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<nav class="navbar navbar-expand-lg navbar-dark bodegazo-navbar sticky-top">
  <div class="container">
    <a class="navbar-brand fw-bold d-flex align-items-center" href="${pageContext.request.contextPath}/inicio" aria-label="Bodegazo de la Teja - Inicio">
      <span class="brand-chip">
        <img src="${pageContext.request.contextPath}/images/logo-bodegazo.png" alt="Bodegazo de la Teja" height="46">
      </span>
    </a>
    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu" aria-controls="navMenu" aria-expanded="false" aria-label="Abrir menú">
      <span class="navbar-toggler-icon"></span>
    </button>
    <div class="collapse navbar-collapse" id="navMenu">
      <ul class="navbar-nav mx-auto mb-2 mb-lg-0">
        <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/inicio">Inicio</a></li>
        <%-- El catálogo público (Productos) es para visitantes/clientes/operativos.
             El Administrador no vende ni cotiza desde aquí: sus funciones viven
             en el Dashboard, así que este menú no le sale por fuera. --%>
        <sec:authorize access="!hasRole('ADMINISTRADOR')">
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" id="productosMenu" role="button" data-bs-toggle="dropdown" aria-expanded="false">Productos<i class="bi bi-chevron-down"></i></a>
            <div class="dropdown-menu mega-menu" aria-labelledby="productosMenu">
              <div class="row g-2">
                <div class="col-6">
                  <a class="mega-item" href="${pageContext.request.contextPath}/tejas-upvc">
                    <span class="mega-logo">
                      <img src="${pageContext.request.contextPath}/images/logo-bodegazo.png" alt="Bodegazo de la Teja" height="44">
                    </span>
                    <span class="mega-titulo"><i class="bi bi-grid-3x3-gap-fill"></i>Tejas UPVC<i class="bi bi-arrow-right"></i></span>
                    <span class="mega-desc">Colonial y trapezoidal, livianas y de larga duración.</span>
                  </a>
                </div>
                <div class="col-6">
                  <a class="mega-item" href="${pageContext.request.contextPath}/impermeabilizantes">
                    <span class="mega-logo">
                      <img src="${pageContext.request.contextPath}/images/logo-bodegon-manto.png" alt="El Bodegón del Manto" height="44">
                    </span>
                    <span class="mega-titulo"><i class="bi bi-droplet-fill"></i>Impermeabilizantes<i class="bi bi-arrow-right"></i></span>
                    <span class="mega-desc">Mantos con y sin foil, autoadhesivos o no.</span>
                  </a>
                </div>
              </div>
            </div>
          </li>
        </sec:authorize>
        <sec:authorize access="hasRole('EMPLEADO')">
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" id="calcMenu" role="button" data-bs-toggle="dropdown" aria-expanded="false">Calculadoras<i class="bi bi-chevron-down"></i></a>
            <ul class="dropdown-menu" aria-labelledby="calcMenu">
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/calculadora-mantos"><i class="bi bi-droplet-half"></i>Calculadora de Mantos</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/calculadora-tejas"><i class="bi bi-grid-3x3-gap"></i>Calculadora de Tejas</a></li>
            </ul>
          </li>
        </sec:authorize>
        <%-- Opciones principales de cada rol: viven aquí arriba (antes estaban
             como botones dentro del Dashboard). El Carrito ya no va en esta
             barra: se abre desde el botón flotante (footer.jsp), el detalle
             de producto y Cotizaciones. --%>
        <sec:authorize access="hasRole('CLIENTE') and !hasAnyRole('EMPLEADO','JEFE_BODEGA','ADMINISTRADOR')">
          <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/pedidos">
              <i class="bi bi-bag-check-fill me-1"></i>Mis pedidos
            </a>
          </li>
        </sec:authorize>
        <sec:authorize access="isAuthenticated() and !hasRole('ADMINISTRADOR')">
          <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/cotizaciones">
              <i class="bi bi-file-earmark-text-fill me-1"></i>Cotizaciones
            </a>
          </li>
        </sec:authorize>
        <%-- Ventas es operación de mostrador (Empleado/Jefe de Bodega). --%>
        <sec:authorize access="hasAnyRole('EMPLEADO','JEFE_BODEGA')">
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" id="ventasMenu" role="button" data-bs-toggle="dropdown" aria-expanded="false"><i class="bi bi-receipt me-1"></i>Ventas<i class="bi bi-chevron-down"></i></a>
            <ul class="dropdown-menu" aria-labelledby="ventasMenu">
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/ventas/cuaderno"><i class="bi bi-camera-fill"></i>Cargar ventas del cuaderno (foto)</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/ventas/rapida"><i class="bi bi-lightning-charge-fill"></i>Venta rápida</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/ventas"><i class="bi bi-clock-history"></i>Historial de ventas</a></li>
            </ul>
          </li>
        </sec:authorize>
        <%-- Jefe de Bodega: sus herramientas agrupadas en "Bodega". --%>
        <sec:authorize access="hasRole('JEFE_BODEGA')">
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" id="bodegaMenu" role="button" data-bs-toggle="dropdown" aria-expanded="false"><i class="bi bi-box-seam-fill me-1"></i>Bodega<i class="bi bi-chevron-down"></i></a>
            <ul class="dropdown-menu" aria-labelledby="bodegaMenu">
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/inventario"><i class="bi bi-box-seam-fill"></i>Gestionar inventario</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/inventario/facturas"><i class="bi bi-receipt-cutoff"></i>Facturas de ingreso</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/plan-cortes"><i class="bi bi-scissors"></i>Plan de Cortes</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/productos"><i class="bi bi-gear-fill"></i>Administrar productos</a></li>
              <li><hr class="dropdown-divider"></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/pedidos"><i class="bi bi-box2-heart-fill"></i>Gestión de pedidos</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/rutas"><i class="bi bi-signpost-split-fill"></i>Rutas de entrega</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/domicilios"><i class="bi bi-sliders"></i>Configurar domicilios</a></li>
            </ul>
          </li>
        </sec:authorize>
        <%-- Administrador: gestión del sistema. --%>
        <sec:authorize access="hasRole('ADMINISTRADOR')">
          <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/usuarios"><i class="bi bi-people-fill me-1"></i>Usuarios</a>
          </li>
          <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/administracion/productos"><i class="bi bi-gear-fill me-1"></i>Productos</a>
          </li>
          <li class="nav-item dropdown">
            <a class="nav-link dropdown-toggle" href="#" id="pedidosMenu" role="button" data-bs-toggle="dropdown" aria-expanded="false"><i class="bi bi-box2-heart-fill me-1"></i>Pedidos<i class="bi bi-chevron-down"></i></a>
            <ul class="dropdown-menu" aria-labelledby="pedidosMenu">
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/pedidos"><i class="bi bi-box2-heart-fill"></i>Gestión de pedidos</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/rutas"><i class="bi bi-signpost-split-fill"></i>Rutas de entrega</a></li>
              <li><a class="dropdown-item" href="${pageContext.request.contextPath}/administracion/domicilios"><i class="bi bi-sliders"></i>Configurar domicilios</a></li>
            </ul>
          </li>
          <sec:authorize access="!hasRole('JEFE_BODEGA')">
            <li class="nav-item">
              <a class="nav-link" href="${pageContext.request.contextPath}/inventario"><i class="bi bi-box-seam-fill me-1"></i>Inventario</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="${pageContext.request.contextPath}/inventario/facturas"><i class="bi bi-receipt-cutoff me-1"></i>Facturas</a>
            </li>
          </sec:authorize>
          <li class="nav-item">
            <a class="nav-link" href="${pageContext.request.contextPath}/dashboard#graficosAdmin"><i class="bi bi-bar-chart-line-fill me-1"></i>Estadísticas</a>
          </li>
        </sec:authorize>
        <%-- Nosotros/Contacto son información para quien compra (visitante o
             cliente). El personal interno ya trabaja aquí, no los necesita. --%>
        <sec:authorize access="!isAuthenticated() or hasRole('CLIENTE')">
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/nosotros">Nosotros</a></li>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/contacto">Contacto</a></li>
        </sec:authorize>
      </ul>
      <ul class="navbar-nav align-items-lg-center">
        <sec:authorize access="isAuthenticated()">
          <sec:authorize access="hasAnyRole('CLIENTE','JEFE_BODEGA','ADMINISTRADOR')">
            <li class="nav-item">
              <a class="nav-link campanita" href="${pageContext.request.contextPath}/notificaciones" aria-label="Avisos">
                <i class="bi bi-bell-fill"></i><span class="d-lg-none ms-1">Avisos</span>
                <c:if test="${avisosSinLeer > 0}"><span class="cuenta"><c:out value="${avisosSinLeer > 99 ? '99+' : avisosSinLeer}"/></span></c:if>
              </a>
            </li>
          </sec:authorize>
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/dashboard"><i class="bi bi-speedometer2 me-1"></i>Mi panel</a></li>
          <li class="nav-item">
            <form action="${pageContext.request.contextPath}/logout" method="post" class="d-inline">
              <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
              <button type="submit" class="btn btn-sm btn-outline-light ms-lg-2"><i class="bi bi-box-arrow-right me-1"></i>Cerrar sesión</button>
            </form>
          </li>
        </sec:authorize>
        <sec:authorize access="!isAuthenticated()">
          <li class="nav-item"><a class="nav-link" href="${pageContext.request.contextPath}/registro"><i class="bi bi-person-plus me-1"></i>Crear cuenta</a></li>
          <li class="nav-item"><a class="btn btn-sm btn-accent ms-lg-2" href="${pageContext.request.contextPath}/login"><i class="bi bi-person-circle me-1"></i>Iniciar sesión</a></li>
        </sec:authorize>
      </ul>
    </div>
  </div>
</nav>
