<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Diseño 3D del techo (Plan de Cortes).
  Primero se piden las medidas de la casa; con eso se calculan las tejas por
  lado, las piezas a cortar, las cerchas y las correas, y se dibuja en 3D.
  El botón "Calcular plan de cortes" manda esas piezas al Plan de Cortes
  (POST /plan-cortes) junto con las medidas de la casa (parámetros casa*),
  para que la página de resultado vuelva a dibujar la misma casa.
  Se usa en plan-cortes-form.jsp y plan-cortes-resultado.jsp. Three.js desde CDN.
--%>
<section class="sim3d" id="sim3d"
         data-lamina-base="${resultado.laminaBaseM}"
         data-tejas="<c:out value='${tejas3dJson}'/>"
         data-piezas="<c:forEach var='r' items='${resultado.resumenCantidades}' varStatus='s'>${r.largo}x${r.cantidad}<c:if test='${!s.last}'>;</c:if></c:forEach>"
         data-c-teja="<c:out value='${param.casaTeja}'/>" data-c-modo="<c:out value='${param.casaModo}'/>" data-c-tipo="<c:out value='${param.casaTipo}'/>"
         data-c-largo="<c:out value='${param.casaLargo}'/>" data-c-ancho="<c:out value='${param.casaAncho}'/>"
         data-c-lado-a="<c:out value='${param.casaLadoA}'/>" data-c-lado-b="<c:out value='${param.casaLadoB}'/>"
         data-c-grados="<c:out value='${param.casaGrados}'/>" data-c-alero="<c:out value='${param.casaAlero}'/>"
         data-c-muro="<c:out value='${param.casaMuro}'/>" data-c-correas="<c:out value='${param.casaCorreas}'/>"
         data-c-cerchas="<c:out value='${param.casaCerchas}'/>">

  <c:if test="${not empty resultado}">
    <div class="mb-3 mt-5">
      <h2 class="h4 fw-bold mb-1"><i class="bi bi-house-gear text-accent me-2"></i>Diseño 3D del techo</h2>
      <p class="text-muted small mb-0">Cambia las medidas de la casa y vuelve a calcular si hace falta. Gira con el mouse o el dedo.</p>
    </div>
  </c:if>

  <div class="row g-3">
    <!-- 1. Datos de la casa -->
    <div class="col-lg-4 order-2 order-lg-1">
      <div class="card card-bodegazo p-3 sim3d-panel">
        <h3 class="h6 fw-bold mb-3"><span class="sim3d-paso">1</span>Datos de la casa</h3>

        <label class="form-label fw-semibold small mb-1">Tipo de techo</label>
        <div class="btn-group w-100 mb-3" role="group">
          <input type="radio" class="btn-check" name="sim3dTipo" id="sim3dDos" value="dos" autocomplete="off">
          <label class="btn btn-sm btn-outline-accent" for="sim3dDos">Dos aguas</label>
          <input type="radio" class="btn-check" name="sim3dTipo" id="sim3dUna" value="una" autocomplete="off">
          <label class="btn btn-sm btn-outline-accent" for="sim3dUna">Una agua</label>
        </div>

        <label class="form-label fw-semibold small mb-1">Las medidas que tengo son</label>
        <div class="btn-group w-100 mb-1" role="group">
          <input type="radio" class="btn-check" name="sim3dModo" id="sim3dModoTecho" value="techo" autocomplete="off" checked>
          <label class="btn btn-sm btn-outline-accent" for="sim3dModoTecho">Del techo</label>
          <input type="radio" class="btn-check" name="sim3dModo" id="sim3dModoPiso" value="piso" autocomplete="off">
          <label class="btn btn-sm btn-outline-accent" for="sim3dModoPiso">De la casa (piso)</label>
        </div>
        <div class="form-text mt-0 mb-3" id="sim3dModoAyuda"></div>

        <div class="row g-2 mb-2">
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dLargo" id="sim3dLargoLbl">Largo de la casa (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dLargo" min="1" max="60" step="0.01" value="8">
          </div>
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dAncho" id="sim3dAnchoLbl">Ancho de la casa (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dAncho" min="1" max="40" step="0.01" value="6">
          </div>
        </div>
        <div class="row g-2 mb-2" id="sim3dLados">
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dLadoA" id="sim3dLadoALbl">Lado A, frente (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dLadoA" min="0.3" step="0.01" value="3">
          </div>
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dLadoB" id="sim3dLadoBLbl">Lado B, atrás (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dLadoB" min="0.3" step="0.01" value="3">
          </div>
          <div class="col-12"><div class="form-text mt-0" id="sim3dLadosAyuda"></div></div>
        </div>

        <label class="form-label fw-semibold small mb-1 mt-2 d-flex justify-content-between" for="sim3dGrados">
          <span>Inclinación (grados)</span><span id="sim3dGradosTxt" class="text-muted fw-normal"></span>
        </label>
        <div class="d-flex gap-2 align-items-center mb-1">
          <input type="range" class="form-range flex-grow-1" id="sim3dGradosRange" min="5" max="40" step="1" value="13">
          <input type="number" class="form-control form-control-sm" id="sim3dGrados" min="3" max="45" step="0.5" value="13" style="width: 5rem">
        </div>
        <div class="form-text mt-0 mb-3">Recomendado: 13°.</div>

        <div class="row g-2 mb-3">
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dMuro">Altura muros (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dMuro" min="1.8" max="6" step="0.05" value="2.5">
          </div>
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dAlero">Alero (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dAlero" min="0" max="1.5" step="0.05" value="0.5">
          </div>
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dCorreas">Correas cada (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dCorreas" min="0.3" max="2" step="0.05" value="0.6">
          </div>
          <div class="col-6">
            <label class="form-label small mb-1" for="sim3dCerchas">Cerchas cada (m)</label>
            <input type="number" class="form-control form-control-sm" id="sim3dCerchas" min="0.6" max="6" step="0.1" value="2">
          </div>
        </div>

        <label class="form-label fw-semibold small mb-1" for="sim3dTeja">Teja del catálogo</label>
        <select class="form-select form-select-sm mb-3" id="sim3dTeja"></select>

        <div class="form-check form-switch mb-1">
          <input class="form-check-input" type="checkbox" id="sim3dCasa" checked>
          <label class="form-check-label small" for="sim3dCasa">Mostrar la casa</label>
        </div>
        <div class="form-check form-switch mb-1">
          <input class="form-check-input" type="checkbox" id="sim3dEstructura">
          <label class="form-check-label small" for="sim3dEstructura">Ver estructura (cerchas y correas)</label>
        </div>
        <div class="form-check form-switch">
          <input class="form-check-input" type="checkbox" id="sim3dMedidas" checked>
          <label class="form-check-label small" for="sim3dMedidas">Mostrar medidas</label>
        </div>
      </div>
    </div>

    <!-- 2. Vista 3D y lo que se necesita -->
    <div class="col-lg-8 order-1 order-lg-2">
      <div class="sim3d-visor" id="sim3dVisor">
        <canvas id="sim3dCanvas" aria-label="Vista 3D de la casa y el techo"></canvas>
        <div class="sim3d-cargando" id="sim3dCargando"><div class="spinner-border text-light" role="status"></div><span>Cargando 3D…</span></div>
        <div class="sim3d-vistas btn-group btn-group-sm" role="group" aria-label="Vistas">
          <button type="button" class="btn btn-light" data-vista="3d" title="Vista 3D"><i class="bi bi-badge-3d"></i></button>
          <button type="button" class="btn btn-light" data-vista="frente">Frente</button>
          <button type="button" class="btn btn-light" data-vista="lado">Lado</button>
          <button type="button" class="btn btn-light" data-vista="arriba">Planta</button>
        </div>
        <div class="sim3d-acciones btn-group btn-group-sm">
          <button type="button" class="btn btn-light" id="sim3dFoto" title="Descargar imagen"><i class="bi bi-camera"></i></button>
          <button type="button" class="btn btn-light" id="sim3dPantalla" title="Pantalla completa"><i class="bi bi-arrows-fullscreen"></i></button>
        </div>
      </div>
      <p class="text-muted small mt-2 mb-3" id="sim3dNota"></p>

      <div class="row g-3">
        <div class="col-md-6">
          <div class="card card-bodegazo p-3 h-100">
            <h3 class="h6 fw-bold mb-2"><span class="sim3d-paso">2</span>Techo</h3>
            <div class="sim3d-datos small" id="sim3dDatos"></div>
          </div>
        </div>
        <div class="col-md-6">
          <div class="card card-bodegazo p-3 h-100">
            <h3 class="h6 fw-bold mb-2"><i class="bi bi-bricks text-accent me-1"></i>Estructura</h3>
            <div class="sim3d-datos small" id="sim3dEstructuraDatos"></div>
          </div>
        </div>
        <div class="col-12">
          <div class="card card-bodegazo p-3">
            <h3 class="h6 fw-bold mb-2"><span class="sim3d-paso">3</span>Piezas de teja que se necesitan</h3>
            <div id="sim3dCortes" class="mb-3"></div>
            <form action="${pageContext.request.contextPath}/plan-cortes" method="post" id="sim3dForm">
              <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
              <div id="sim3dOcultos"></div>
              <button type="submit" class="btn btn-accent w-100">
                <i class="bi bi-calculator me-1"></i> ${empty resultado ? 'Calcular plan de cortes' : 'Recalcular plan de cortes con estas medidas'}
              </button>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</section>

<style>
  .sim3d-visor { position: relative; width: 100%; aspect-ratio: 16 / 10; min-height: 320px; border-radius: var(--bz-r, 16px); overflow: hidden; background: linear-gradient(180deg, #9cc3e4 0%, #dfeaf2 60%, #e9e2d6 100%); box-shadow: 0 10px 30px rgba(22, 17, 14, .12); }
  .sim3d-visor canvas { display: block; width: 100% !important; height: 100% !important; touch-action: none; cursor: grab; }
  .sim3d-visor canvas:active { cursor: grabbing; }
  .sim3d-visor:fullscreen { aspect-ratio: auto; border-radius: 0; }
  .sim3d-vistas { position: absolute; left: 12px; bottom: 12px; box-shadow: 0 4px 14px rgba(0,0,0,.15); }
  .sim3d-acciones { position: absolute; right: 12px; bottom: 12px; box-shadow: 0 4px 14px rgba(0,0,0,.15); }
  .sim3d-cargando { position: absolute; inset: 0; display: flex; gap: .6rem; align-items: center; justify-content: center; color: #fff; background: rgba(22,17,14,.55); font-weight: 600; }
  .sim3d-cargando.d-none { display: none !important; }
  .sim3d-datos dl { display: grid; grid-template-columns: auto 1fr; gap: .25rem .75rem; margin: 0; }
  .sim3d-datos dt { font-weight: 500; color: var(--bz-piedra, #6e625a); }
  .sim3d-datos dd { margin: 0; text-align: right; font-weight: 700; }
  .sim3d-paso { display: inline-flex; align-items: center; justify-content: center; width: 1.4rem; height: 1.4rem; border-radius: 50%; background: var(--bz-teja, #b8341c); color: #fff; font-size: .75rem; margin-right: .45rem; }
  .sim3d-chip { display: inline-block; width: .8rem; height: .8rem; border-radius: 3px; vertical-align: -1px; margin-right: .3rem; border: 1px solid rgba(0,0,0,.15); }
  @media (max-width: 575.98px) { .sim3d-visor { aspect-ratio: 4 / 5; } .sim3d-vistas .btn { padding: .2rem .45rem; } }
</style>

<script type="importmap">
{ "imports": {
    "three": "https://cdn.jsdelivr.net/npm/three@0.160.0/build/three.module.js",
    "three/addons/": "https://cdn.jsdelivr.net/npm/three@0.160.0/examples/jsm/"
} }
</script>
<script type="module" src="${pageContext.request.contextPath}/js/plan-cortes-3d.js"></script>
<script>
  // Si Three.js no carga (sin internet o CDN bloqueado), avisar en vez de quedarse cargando.
  setTimeout(function () {
    if (!window.__sim3dOk) {
      var c = document.getElementById('sim3dCargando');
      if (c) c.innerHTML = '<span class="px-3 text-center">No se pudo cargar la vista 3D. Revisa la conexión a internet y recarga la página.</span>';
    }
  }, 15000);
</script>
