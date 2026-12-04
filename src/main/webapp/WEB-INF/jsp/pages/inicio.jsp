<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <!-- ================= HERO =================
       FOTO DEL LOCAL: coloca la fotografía real del establecimiento en
         src/main/webapp/images/local/fachada.jpg
       (ver images/local/LEEME.txt). Se muestra con baja opacidad detrás de
       los degradados. Mientras el archivo no exista, el hero se ve solo con
       el degradado y el patrón de tejas, sin espacios vacíos. -->
  <section class="home-hero">
    <div class="hero-foto" role="img" aria-label="Fachada del local de Bodegazo de la Teja"
         style="--hero-foto: url('${pageContext.request.contextPath}/images/local/fachada.jpg');"></div>
    <div class="hero-velo"></div>
    <div class="hero-patron"></div>
    <span class="hero-orbe hero-orbe-1"></span>
    <span class="hero-orbe hero-orbe-2"></span>

    <div class="container position-relative">
      <div class="row align-items-center g-5">
        <div class="col-lg-7 hero-entrada">
          <span class="eyebrow-hero">
            <span class="punto"><i class="bi bi-house-door-fill"></i></span>
            Importadores directos &middot; 14 años de experiencia
          </span>

          <h1>Impermeabilizaciones y <span class="text-gradient">Tejas UPVC</span> de calidad</h1>

          <p class="hero-lead">Todo lo que necesitas para tu cubierta, con asesoría técnica y cálculo exacto de material.</p>

          <div class="hero-acciones">
            <sec:authorize access="hasRole('EMPLEADO')">
              <a href="${pageContext.request.contextPath}/calculadora-tejas" class="btn btn-accent btn-lg">
                <i class="bi bi-calculator-fill"></i> Calcula tus tejas
              </a>
              <a href="${pageContext.request.contextPath}/calculadora-mantos" class="btn btn-outline-light btn-lg">
                <i class="bi bi-calculator"></i> Calcula tus mantos
              </a>
            </sec:authorize>
            <sec:authorize access="!hasRole('EMPLEADO')">
              <a href="${pageContext.request.contextPath}/tejas-upvc" class="btn btn-accent btn-lg">
                <i class="bi bi-grid-3x3-gap-fill"></i> Ver Tejas UPVC <i class="bi bi-arrow-right"></i>
              </a>
              <a href="${pageContext.request.contextPath}/impermeabilizantes" class="btn btn-outline-light btn-lg">
                <i class="bi bi-droplet-fill"></i> Ver Impermeabilizantes
              </a>
            </sec:authorize>
          </div>

          <div class="hero-confianza">
            <div><i class="bi bi-patch-check-fill"></i> Calidad garantizada</div>
            <div><i class="bi bi-rulers"></i> Cálculo exacto</div>
            <div><i class="bi bi-headset"></i> Asesoría experta</div>
          </div>
        </div>

        <div class="col-lg-5">
          <div class="hero-composicion">
            <a href="${pageContext.request.contextPath}/tejas-upvc" class="hero-linea glass">
              <span class="logo-caja">
                <img src="${pageContext.request.contextPath}/images/logo-bodegazo.png" alt="Bodegazo de la Teja">
              </span>
              <span>
                <span class="titulo d-block">Tejas UPVC</span>
                <span class="detalle d-block">Colonial y trapezoidal</span>
              </span>
              <span class="flecha"><i class="bi bi-arrow-right"></i></span>
            </a>
            <a href="${pageContext.request.contextPath}/impermeabilizantes" class="hero-linea glass">
              <span class="logo-caja">
                <img src="${pageContext.request.contextPath}/images/logo-bodegon-manto.png" alt="El Bodegón del Manto">
              </span>
              <span>
                <span class="titulo d-block">Impermeabilizantes</span>
                <span class="detalle d-block">Mantos con y sin foil</span>
              </span>
              <span class="flecha"><i class="bi bi-arrow-right"></i></span>
            </a>
            <div class="hero-sello">
              <span class="numero">14</span>
              <span class="texto">años asesorando<br>cubiertas e impermeabilización</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <span class="hero-scroll" aria-hidden="true"></span>
    <div class="hero-tejado" aria-hidden="true">
      <svg viewBox="0 0 1440 56" preserveAspectRatio="none"><path fill="currentColor" d="M0 56V40L720 6l720 34v16z"/></svg>
    </div>
  </section>

  <!-- ================= NUESTRAS EMPRESAS ================= -->
  <section class="section pt-5">
    <div class="container">
      <div class="section-head">
        <span class="eyebrow eyebrow-center">Dos marcas, un mismo respaldo</span>
        <h2>Nuestras empresas y sus líneas de producto</h2>
        <p>Elige la línea que necesitas para tu proyecto y explora el catálogo completo.</p>
      </div>

      <div class="row g-4">
        <div class="col-md-6">
          <a href="${pageContext.request.contextPath}/impermeabilizantes" class="card card-bodegazo card-hover marca-card text-decoration-none text-reset">
            <div class="marca-cabecera">
              <span class="marca-numero">01</span>
              <img src="${pageContext.request.contextPath}/images/logo-bodegon-manto.png" alt="El Bodegón del Manto">
            </div>
            <div class="marca-cuerpo">
              <h3>Impermeabilizantes</h3>
              <p>Mantos con y sin foil de aluminio, autoadhesivos o no, en distintos grosores — traslapo garantizado para máxima duración.</p>
              <div class="chips">
                <span class="chip"><i class="bi bi-layers-fill text-accent"></i>Con y sin foil</span>
                <span class="chip"><i class="bi bi-sticky-fill text-accent"></i>Autoadhesivos</span>
                <span class="chip"><i class="bi bi-arrows-collapse text-accent"></i>Varios grosores</span>
              </div>
              <span class="btn btn-outline-accent mt-auto align-self-start">Ver catálogo <i class="bi bi-arrow-right ms-1"></i></span>
            </div>
          </a>
        </div>
        <div class="col-md-6">
          <a href="${pageContext.request.contextPath}/tejas-upvc" class="card card-bodegazo card-hover marca-card text-decoration-none text-reset">
            <div class="marca-cabecera">
              <span class="marca-numero">02</span>
              <img src="${pageContext.request.contextPath}/images/logo-bodegazo.png" alt="Bodegazo de la Teja">
            </div>
            <div class="marca-cuerpo">
              <h3>Tejas UPVC</h3>
              <p>Tejas plásticas resistentes, livianas y de larga duración, en presentación colonial y trapezoidal.</p>
              <div class="chips">
                <span class="chip"><i class="bi bi-feather text-accent"></i>Livianas</span>
                <span class="chip"><i class="bi bi-shield-check text-accent"></i>Resistentes</span>
                <span class="chip"><i class="bi bi-house-door-fill text-accent"></i>Colonial y trapezoidal</span>
              </div>
              <span class="btn btn-outline-accent mt-auto align-self-start">Ver catálogo <i class="bi bi-arrow-right ms-1"></i></span>
            </div>
          </a>
        </div>
      </div>
    </div>
  </section>

  <!-- ================= POR QUÉ ELEGIRNOS ================= -->
  <section class="section section-alt patron-tejas">
    <div class="container">
      <div class="section-head">
        <span class="eyebrow eyebrow-center">Por qué elegirnos</span>
        <h2>¿Por qué elegir Bodegazo de la Teja?</h2>
      </div>
      <div class="row g-4">
        <div class="col-md-4">
          <div class="feature">
            <span class="num">01</span>
            <span class="icono-teja"><i class="bi bi-patch-check-fill"></i></span>
            <h3>Calidad garantizada</h3>
            <p>Productos certificados, listos para proyectos residenciales e industriales.</p>
          </div>
        </div>
        <div class="col-md-4">
          <div class="feature">
            <span class="num">02</span>
            <span class="icono-teja"><i class="bi bi-calculator-fill"></i></span>
            <h3>Cálculo exacto</h3>
            <p>Calculadoras de mantos y tejas que consideran traslapos reales, sin desperdicio.</p>
          </div>
        </div>
        <div class="col-md-4">
          <div class="feature">
            <span class="num">03</span>
            <span class="icono-teja"><i class="bi bi-headset"></i></span>
            <h3>Asesoría experta</h3>
            <p>Cotizaciones personalizadas y acompañamiento técnico en cada compra.</p>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- ================= IMPORTADORES DIRECTOS ================= -->
  <section class="section">
    <div class="container">
      <div class="banda-oscura">
        <div class="row g-5 align-items-center">
          <div class="col-lg-6">
            <span class="eyebrow">Sin intermediarios</span>
            <h2 class="mt-3 mb-3">Importadores directos de tejas UPVC</h2>
            <p class="mb-4">Traemos las tejas nosotros mismos, sin intermediarios de por medio. Eso nos permite ofrecer precios más justos y controlar de primera mano la calidad de cada lote que llega a bodega.</p>
            <sec:authorize access="!isAuthenticated() or hasRole('CLIENTE')">
              <a href="${pageContext.request.contextPath}/nosotros" class="btn btn-outline-light">Conoce nuestra historia <i class="bi bi-arrow-right ms-1"></i></a>
            </sec:authorize>
          </div>
          <div class="col-lg-6">
            <div class="row g-3">
              <div class="col-6">
                <div class="dato glass">
                  <i class="bi bi-calendar-check"></i>
                  <div class="valor">14 años</div>
                  <div class="etiqueta-dato">en el negocio de los impermeabilizantes</div>
                </div>
              </div>
              <div class="col-6">
                <div class="dato glass">
                  <i class="bi bi-globe-americas"></i>
                  <div class="valor">Directo</div>
                  <div class="etiqueta-dato">importación propia, sin intermediarios</div>
                </div>
              </div>
              <div class="col-6">
                <div class="dato glass">
                  <i class="bi bi-buildings"></i>
                  <div class="valor">2 líneas</div>
                  <div class="etiqueta-dato">tejas UPVC e impermeabilizantes</div>
                </div>
              </div>
              <div class="col-6">
                <div class="dato glass">
                  <i class="bi bi-people-fill"></i>
                  <div class="valor">Familiar</div>
                  <div class="etiqueta-dato">asesoría personalizada en cada compra</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <!-- ================= LLAMADO A LA ACCIÓN ================= -->
  <section class="pb-5 mb-4">
    <div class="container">
      <div class="cta-final">
        <div class="row g-4 align-items-center">
          <div class="col-lg-8">
            <h2 class="mb-2">¿Tienes un proyecto de cubierta?</h2>
            <p class="mb-0">Escríbenos y te ayudamos a encontrar el material ideal para tu proyecto.</p>
          </div>
          <div class="col-lg-4 d-flex flex-wrap gap-2 justify-content-lg-end">
            <a href="https://wa.me/57${empresaWhatsapp}" target="_blank" rel="noopener" class="btn btn-light btn-lg">
              <i class="bi bi-whatsapp me-1"></i> WhatsApp
            </a>
            <sec:authorize access="!isAuthenticated() or hasRole('CLIENTE')">
              <a href="${pageContext.request.contextPath}/contacto" class="btn btn-outline-light btn-lg">Contacto</a>
            </sec:authorize>
          </div>
        </div>
      </div>
    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
