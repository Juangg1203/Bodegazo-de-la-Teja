<%@ page contentType="text/html;charset=UTF-8" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <section class="hero-section">
    <div class="container text-center">
      <span class="eyebrow eyebrow-center mb-3">Nosotros</span>
      <h1 class="mb-2">Sobre Bodegazo de la Teja</h1>
      <p class="lead mb-0">Impermeabilizaciones y tejas UPVC, con la experiencia que tu proyecto merece.</p>
    </div>
  </section>

  <section class="section">
    <div class="container">
      <div class="row g-5 align-items-center">
        <div class="col-lg-6">
          <span class="eyebrow">Nuestro origen</span>
          <h2 class="fw-bold mt-2 mb-3">Nuestra historia</h2>
          <p class="text-muted fs-5">
            Bodegazo de la Teja nació con un propósito claro: ofrecer materiales de
            impermeabilización y cubiertas de la más alta calidad, con precios justos
            y asesoría técnica real para quienes construyen y remodelan.
          </p>
          <p class="text-muted">
            Hoy trabajamos con proveedores certificados y un equipo que entiende de
            traslapos, resistencia y durabilidad — no solo de ventas.
          </p>
        </div>
        <div class="col-lg-6">
          <div class="row g-3">
            <div class="col-6">
              <div class="card card-bodegazo valor-card">
                <span class="icono-teja mx-auto"><i class="bi bi-award-fill"></i></span>
                <h5 class="fw-bold mb-0">Calidad certificada</h5>
              </div>
            </div>
            <div class="col-6">
              <div class="card card-bodegazo valor-card">
                <span class="icono-teja mx-auto"><i class="bi bi-truck"></i></span>
                <h5 class="fw-bold mb-0">Entrega confiable</h5>
              </div>
            </div>
            <div class="col-6">
              <div class="card card-bodegazo valor-card">
                <span class="icono-teja mx-auto"><i class="bi bi-people-fill"></i></span>
                <h5 class="fw-bold mb-0">Asesoría experta</h5>
              </div>
            </div>
            <div class="col-6">
              <div class="card card-bodegazo valor-card">
                <span class="icono-teja mx-auto"><i class="bi bi-graph-up-arrow"></i></span>
                <h5 class="fw-bold mb-0">Precios justos</h5>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </section>

  <section class="section pt-0">
    <div class="container">
      <div class="banda-oscura">
        <div class="row g-5 align-items-center">
          <div class="col-md-5 text-center">
            <div class="glass p-4 d-inline-block">
              <img src="${pageContext.request.contextPath}/images/nosotros/importacion.svg" alt="Importación desde China" class="img-fluid rounded" style="max-width: 300px;">
            </div>
          </div>
          <div class="col-md-7">
            <span class="eyebrow">Sin intermediarios</span>
            <h2 class="fw-bold mt-2 mb-3">Importadores directos</h2>
            <p>
              Somos importadores directos de tejas UPVC — las traemos nosotros mismos desde
              China, sin intermediarios de por medio. Eso nos permite ofrecer precios más
              justos y controlar de primera mano la calidad de cada lote que llega a bodega.
            </p>
            <p class="mb-0">
              Llevamos <strong class="text-white">14 años</strong> en el negocio de los impermeabilizantes,
              con experiencia real en asesoramiento personalizado — cada cliente recibe una
              recomendación pensada para su proyecto, no una venta genérica.
            </p>
          </div>
        </div>
      </div>
    </div>
  </section>

  <section class="section section-alt patron-tejas">
    <div class="container">
      <div class="row g-5 align-items-center">
        <div class="col-md-4 text-center">
          <div class="foto-marco">
            <img src="${pageContext.request.contextPath}/images/nosotros/equipo.jpg" alt="Equipo de trabajo de Bodegazo de la Teja en la bodega" class="img-fluid rounded-4 shadow-sm" loading="lazy" style="max-width: 360px; width: 100%;">
          </div>
          <p class="text-muted small mt-3 mb-0">Nuestro equipo de trabajo</p>
        </div>
        <div class="col-md-8">
          <span class="eyebrow">Quiénes somos</span>
          <h2 class="fw-bold mt-2 mb-3">Detrás de Bodegazo de la Teja</h2>
          <p class="text-muted fs-5 mb-0">
            Un negocio familiar hecho con la experiencia de 14 años en el sector — conocemos
            las cubiertas y los impermeabilizantes desde la práctica, no solo desde el
            mostrador, y eso es lo que nos permite asesorar de verdad a cada cliente.
          </p>
        </div>
      </div>
    </div>
  </section>

  <section class="section">
    <div class="container">
      <div class="section-head mb-0">
        <span class="eyebrow eyebrow-center">Propósito</span>
        <h2>Nuestra misión</h2>
        <p>
          Ser el proveedor de confianza en impermeabilizaciones y cubiertas UPVC,
          acompañando a nuestros clientes con productos duraderos y herramientas
          de cálculo precisas que evitan el desperdicio de material.
        </p>
        <div class="divider-cumbrera mt-4" aria-hidden="true">
          <svg viewBox="0 0 34 16"><path d="M1 15 17 2l16 13" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"/></svg>
        </div>
      </div>
    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
