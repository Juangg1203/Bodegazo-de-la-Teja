/*
 * Diseño 3D del techo — Plan de Cortes (Bodegazo de la Teja)
 *
 * Flujo: primero se piden las medidas de la casa (largo, ancho, una o dos
 * aguas y el ancho de cada lado), la inclinación (13° recomendado) y la
 * separación de correas (60 cm) y cerchas (2 m). Con eso se calcula:
 *   - largo de cada faldón y cuántas tejas van por lado
 *   - las piezas a cortar (se mandan al Plan de Cortes para saber cuántas láminas comprar)
 *   - cuántas cerchas y correas lleva la estructura
 * y se dibuja la casa con el techo en 3D, con el perfil y color reales de la teja:
 *   - Colonial: ondas redondas con escalones cada 33 cm (imitan teja de barro)
 *   - Trapezoidal cresta alta / cresta baja: crestas trapezoidales
 *
 * Three.js se carga desde CDN (ver el importmap en plan-cortes-3d.jsp).
 */
import * as THREE from 'three';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';

const raiz = document.getElementById('sim3d');
if (raiz) iniciar();

function iniciar() {
  const $ = (id) => document.getElementById(id);
  const canvas = $('sim3dCanvas');
  const visor = $('sim3dVisor');
  window.__sim3dOk = true;

  const TRASLAPO_LATERAL = 0.10;
  const TRASLAPO_LONGITUDINAL = 0.20;

  /* ------------------------------------------------------------------ */
  /* Datos de la página                                                 */
  /* ------------------------------------------------------------------ */
  const ds = raiz.dataset;
  const laminaBase = parseFloat(ds.laminaBase) || 0;
  const piezas = (ds.piezas || '').split(';').map((t) => {
    const [l, n] = t.split('x');
    return { largo: parseFloat(l), cantidad: parseInt(n, 10) };
  }).filter((p) => p.largo > 0 && p.cantidad > 0).sort((a, b) => b.largo - a.largo);

  let catalogo = [];
  try { catalogo = JSON.parse(ds.tejas || '[]'); } catch (e) { catalogo = []; }
  const tejas = catalogo.map(describirTeja).filter(Boolean);
  if (!tejas.length) {
    // Respaldo si el catálogo no tiene tejas: los tres perfiles genéricos.
    [['Colonial Terracota 5.90m', 1.05], ['Trapezoidal Cresta Alta Roja 5.90m', 1.10], ['Cresta Baja Blanca 5.90m', 1.10]]
      .forEach(([n, a]) => tejas.push(describirTeja({ codigo: n, nombre: 'Teja ' + n, anchoM: a, largoM: 5.9 })));
  }

  /* ------------------------------------------------------------------ */
  /* Controles                                                          */
  /* ------------------------------------------------------------------ */
  const selTeja = $('sim3dTeja');
  const grupos = { colonial: 'Colonial', alta: 'Trapezoidal cresta alta', baja: 'Cresta baja' };
  Object.entries(grupos).forEach(([perfil, titulo]) => {
    const lista = tejas.filter((t) => t.perfil === perfil);
    if (!lista.length) return;
    const og = document.createElement('optgroup');
    og.label = titulo;
    lista.forEach((t) => {
      const o = document.createElement('option');
      o.value = t.codigo;
      o.textContent = t.nombre;
      og.appendChild(o);
    });
    selTeja.appendChild(og);
  });
  const baseBuscada = laminaBase || 11.8;
  const porDefecto = tejas.find((t) => t.perfil === 'colonial' && /terracota/i.test(t.nombre) && Math.abs(t.largo - baseBuscada) < 0.05)
    || tejas.find((t) => t.perfil === 'colonial') || tejas[0];
  selTeja.value = porDefecto.codigo;

  const num = (id, def) => { const v = parseFloat(String($(id).value).replace(',', '.')); return isFinite(v) ? v : def; };
  const fijar = (id, v) => { $(id).value = (Math.round(v * 100) / 100).toString(); };

  // Valores que vienen de un cálculo anterior (al volver del Plan de Cortes)
  const previo = {
    teja: ds.cTeja, tipo: ds.cTipo, modo: ds.cModo, largo: ds.cLargo, ancho: ds.cAncho, ladoA: ds.cLadoA, ladoB: ds.cLadoB,
    grados: ds.cGrados, alero: ds.cAlero, muro: ds.cMuro, correas: ds.cCorreas, cerchas: ds.cCerchas,
  };
  let notaOrigen = '';
  if (previo.largo && previo.ancho) {
    if (previo.teja && tejas.some((t) => t.codigo === previo.teja)) selTeja.value = previo.teja;
    $(previo.tipo === 'una' ? 'sim3dUna' : 'sim3dDos').checked = true;
    if (previo.modo === 'piso') $('sim3dModoPiso').checked = true;
    [['sim3dLargo', 'largo'], ['sim3dAncho', 'ancho'], ['sim3dLadoA', 'ladoA'], ['sim3dLadoB', 'ladoB'], ['sim3dGrados', 'grados'],
      ['sim3dAlero', 'alero'], ['sim3dMuro', 'muro'], ['sim3dCorreas', 'correas'], ['sim3dCerchas', 'cerchas']]
      .forEach(([id, k]) => { if (previo[k] !== undefined && previo[k] !== '') $(id).value = previo[k]; });
  } else if (piezas.length) {
    // Vino del cálculo "por piezas": se arma una casa aproximada con esas tejas.
    disenoDesdePiezas();
    notaOrigen = 'Casa aproximada a partir de las piezas del plan. Cambia las medidas para ajustarla.';
  } else {
    $('sim3dDos').checked = true;
  }
  $('sim3dGradosRange').value = num('sim3dGrados', 13);

  function disenoDesdePiezas() {
    const t = tejas.find((x) => x.codigo === selTeja.value) || porDefecto;
    const u = t.ancho - t.traslapo;
    const p = piezas[0];
    const dos = piezas.every((x) => x.cantidad >= 2);
    $('sim3dModoTecho').checked = true;
    $(dos ? 'sim3dDos' : 'sim3dUna').checked = true;
    const n = dos ? Math.ceil(p.cantidad / 2) : p.cantidad;
    fijar('sim3dLargo', n * u + t.traslapo);
    if (dos) { fijar('sim3dAncho', p.largo * 2); fijar('sim3dLadoA', p.largo); fijar('sim3dLadoB', p.largo); }
    else fijar('sim3dAncho', p.largo);
  }

  const ctl = {
    teja: () => tejas.find((t) => t.codigo === selTeja.value) || porDefecto,
    tipo: () => (document.querySelector('input[name="sim3dTipo"]:checked') || {}).value || 'dos',
    modo: () => (document.querySelector('input[name="sim3dModo"]:checked') || {}).value || 'techo',
    largo: () => clamp(num('sim3dLargo', 8), 1, 60),
    ancho: () => clamp(num('sim3dAncho', 6), 1, 40),
    ladoA: () => clamp(num('sim3dLadoA', 3), 0.3, 40),
    ladoB: () => clamp(num('sim3dLadoB', 3), 0.3, 40),
    grados: () => clamp(num('sim3dGrados', 13), 3, 45),
    muro: () => clamp(num('sim3dMuro', 2.5), 1.8, 6),
    alero: () => clamp(num('sim3dAlero', 0.5), 0, 1.5),
    correas: () => clamp(num('sim3dCorreas', 0.6), 0.3, 2),
    cerchas: () => clamp(num('sim3dCerchas', 2), 0.6, 6),
    casa: () => $('sim3dCasa').checked,
    estructura: () => $('sim3dEstructura').checked,
    medidas: () => $('sim3dMedidas').checked,
  };

  /* ------------------------------------------------------------------ */
  /* Cálculo a partir de las medidas de la casa                         */
  /* ------------------------------------------------------------------ */
  function calcular() {
    const teja = ctl.teja();
    const tipo = ctl.tipo();
    const ang = (ctl.grados() * Math.PI) / 180;
    const cos = Math.cos(ang), tan = Math.tan(ang);
    const alero = ctl.alero(), hMuro = ctl.muro();
    const modo = ctl.modo();
    // Lo que escribió el usuario. "techo": medidas del techo (el ancho ES el largo de la teja);
    // "piso": medidas de la casa en el piso (se suma alero y se corrige por la inclinación).
    const medida = { L: ctl.largo(), ancho: ctl.ancho(), ladoA: ctl.ladoA(), ladoB: ctl.ladoB() };
    let L = medida.L, ancho = medida.ancho, ladoA = medida.ladoA, ladoB = medida.ladoB;
    if (modo === 'techo') {
      // La casa (muros) se deduce quitando el alero a las medidas del techo
      L = Math.max(0.5, medida.L - 2 * alero);
      if (tipo === 'dos') {
        ladoA = Math.max(0.3, medida.ladoA * cos - alero);
        ladoB = Math.max(0.3, medida.ladoB * cos - alero);
        ancho = ladoA + ladoB;
      } else {
        ancho = Math.max(0.5, medida.ancho * cos - 2 * alero);
      }
    }
    const util = teja.ancho - teja.traslapo;
    const base = teja.largo;

    // Tejas a lo largo de la casa (con alero en las culatas)
    const frente = modo === 'techo' ? medida.L : L + 2 * alero;
    const n = Math.max(1, Math.ceil((frente - teja.traslapo) / util - 1e-6));
    const cubierto = n * util + teja.traslapo;

    let lados, yCumbrera, casa;
    if (tipo === 'dos') {
      const a = ladoA, b = ladoB;
      yCumbrera = hMuro + Math.max(a, b) * tan;
      lados = [
        { id: 'A', nombre: 'Lado A (frente)', lado: a, s: 1, zTop: 0, yTop: yCumbrera, medida: medida.ladoA },
        { id: 'B', nombre: 'Lado B (atrás)', lado: b, s: -1, zTop: 0, yTop: yCumbrera, medida: medida.ladoB },
      ];
      lados.forEach((l) => { l.horiz = l.lado + alero; l.hMuro = yCumbrera - l.lado * tan; });
      casa = { tipo, x0: -L / 2, x1: L / 2, zF: a, zB: -b, hF: lados[0].hMuro, hB: lados[1].hMuro, yCumbrera };
    } else {
      const hAtras = hMuro + ancho * tan;
      yCumbrera = hAtras + alero * tan;
      lados = [{ id: 'U', nombre: 'Tejas del techo', lado: ancho, s: 1, zTop: -ancho / 2 - alero, yTop: yCumbrera, horiz: ancho + 2 * alero, hMuro, medida: medida.ancho }];
      casa = { tipo, x0: -L / 2, x1: L / 2, zF: ancho / 2, zB: -ancho / 2, hF: hMuro, hB: hAtras, yCumbrera };
    }

    // Largo de cada faldón y piezas por columna (si no alcanza una lámina, se empalma con 20 cm de traslapo)
    lados.forEach((l) => {
      l.S = modo === 'techo' ? Math.round(l.medida * 100) / 100 : Math.ceil((l.horiz / cos) * 100) / 100;
      if (l.S <= base + 1e-6) {
        l.piezas = [l.S];
      } else {
        const k = Math.ceil((l.S - TRASLAPO_LONGITUDINAL) / (base - TRASLAPO_LONGITUDINAL) - 1e-6);
        l.piezas = Array(k - 1).fill(base);
        l.piezas.push(Math.ceil((l.S - (k - 1) * (base - TRASLAPO_LONGITUDINAL)) * 100) / 100);
      }
      l.n = n;
      l.zEave = l.zTop + l.s * l.S * cos;
    });

    // Lista de cortes (se juntan medidas iguales)
    const mapa = new Map();
    lados.forEach((l) => l.piezas.forEach((p) => mapa.set(p.toFixed(2), (mapa.get(p.toFixed(2)) || 0) + l.n)));
    const cortes = [...mapa.entries()].map(([largo, cantidad]) => ({ largo: parseFloat(largo), cantidad })).sort((a, b) => b.largo - a.largo);

    // Estructura
    const sepC = ctl.cerchas(), sepP = ctl.correas();
    const nCerchas = Math.max(2, Math.ceil(L / sepC - 1e-6) + 1);
    const pasoCercha = L / (nCerchas - 1);
    lados.forEach((l) => {
      l.nCorreas = Math.max(2, Math.ceil((l.S - 0.1) / sepP - 1e-6) + 1);
      l.pasoCorrea = (l.S - 0.1) / (l.nCorreas - 1);
    });
    const totalCorreas = lados.reduce((s, l) => s + l.nCorreas, 0);

    const area = lados.reduce((s, l) => s + l.S * cubierto, 0);
    return {
      teja, tipo, modo, medida, ang, alero, hMuro, L, ancho, util, base, frente, n, cubierto, lados, yCumbrera, casa,
      cortes, nCerchas, pasoCercha, totalCorreas, metrosCorrea: totalCorreas * cubierto, area,
    };
  }

  /* ------------------------------------------------------------------ */
  /* Escena                                                             */
  /* ------------------------------------------------------------------ */
  const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, preserveDrawingBuffer: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
  renderer.shadowMap.enabled = true;
  renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  renderer.outputColorSpace = THREE.SRGBColorSpace;
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.05;

  const scene = new THREE.Scene();
  scene.background = cielo();
  scene.fog = new THREE.Fog(0xdfe8ee, 60, 160);

  const camera = new THREE.PerspectiveCamera(40, 1, 0.1, 500);
  const controls = new OrbitControls(camera, canvas);
  controls.enableDamping = true;
  controls.dampingFactor = 0.08;
  controls.maxPolarAngle = Math.PI * 0.495;
  controls.minDistance = 2;
  controls.maxDistance = 140;

  scene.add(new THREE.HemisphereLight(0xdbeeff, 0x8a7a62, 0.85));
  const sol = new THREE.DirectionalLight(0xfff1dc, 2.4);
  sol.castShadow = true;
  sol.shadow.mapSize.set(2048, 2048);
  sol.shadow.bias = -0.0004;
  sol.shadow.normalBias = 0.02;
  scene.add(sol, sol.target);

  const suelo = new THREE.Mesh(new THREE.CircleGeometry(150, 64), new THREE.MeshStandardMaterial({ map: texturaPasto(), roughness: 1 }));
  suelo.rotation.x = -Math.PI / 2;
  suelo.receiveShadow = true;
  scene.add(suelo);

  let modelo = null, medidas = null, dims = null;
  const cacheGeo = new Map();
  const cacheMat = new Map();
  const madera = new THREE.MeshStandardMaterial({ color: 0x8a5a36, roughness: 0.85 });
  const metal = new THREE.MeshStandardMaterial({ color: 0x9aa1a8, roughness: 0.4, metalness: 0.6 });

  function construir(reencuadrar) {
    const d = calcular();
    if (modelo) { scene.remove(modelo); liberar(modelo); }
    modelo = new THREE.Group();
    scene.add(modelo);

    // --- Tejas --- (con "Ver estructura" se vuelven semitransparentes para ver cerchas y correas)
    const mat = ctl.estructura() ? materialRayosX(d.teja) : materialTeja(d.teja);
    d.lados.forEach((l) => {
      const faldon = new THREE.Group();
      // Coordenadas locales del faldón: x a lo ancho, z bajando por la pendiente desde arriba.
      for (let i = 0; i < d.n; i++) {
        let z = 0;
        l.piezas.forEach((p, j) => {
          const m = new THREE.Mesh(geometriaTeja(d.teja, p), mat);
          // Tejas alternas 4 mm arriba (traslapo lateral); en empalmes la de arriba monta sobre la de abajo
          m.position.set(-d.cubierto / 2 + i * d.util, (i % 2) * 0.004 + (l.piezas.length - 1 - j) * 0.008, z);
          m.castShadow = true; m.receiveShadow = true;
          faldon.add(m);
          z += p - TRASLAPO_LONGITUDINAL;
        });
      }
      const pivote = new THREE.Group();
      pivote.add(faldon);
      faldon.rotation.x = d.ang;
      pivote.position.set(0, l.yTop + 0.02, l.zTop);
      if (l.s < 0) pivote.scale.z = -1;     // lado B en espejo
      modelo.add(pivote);
    });

    if (d.tipo === 'dos') modelo.add(caballete(d.teja, d.cubierto, d.yCumbrera, mat));

    // --- Estructura ---
    const conCasa = ctl.casa();
    if (ctl.estructura() || !conCasa) modelo.add(estructura(d, conCasa));

    // --- Casa ---
    if (conCasa) modelo.add(construirCasa(d.casa));

    // --- Cotas ---
    if (medidas) { scene.remove(medidas); liberar(medidas); }
    medidas = construirCotas(d);
    medidas.visible = ctl.medidas();
    scene.add(medidas);

    // --- Sol y sombras a la medida del modelo ---
    const fondoTotal = d.lados.reduce((s, l) => Math.max(s, Math.abs(l.zEave)), 0) * 2;
    const r = Math.max(d.cubierto, fondoTotal, 5);
    sol.position.set(r * 0.9, r * 1.4, r * 1.1);
    const sc = sol.shadow.camera;
    sc.left = sc.bottom = -r * 1.2; sc.right = sc.top = r * 1.2; sc.near = 0.5; sc.far = r * 5;
    sc.updateProjectionMatrix();

    dims = { r, yCumbrera: d.yCumbrera, zc: (d.casa.zF + d.casa.zB) / 2 };
    actualizarPanel(d);
    if (reencuadrar) vista('3d');
  }

  /* ------------------------------------------------------------------ */
  /* Perfiles de teja                                                   */
  /* ------------------------------------------------------------------ */
  function describirTeja(p) {
    const nombre = p.nombre || '';
    const n = (nombre + ' ' + (p.codigo || '')).toLowerCase();
    let perfil = null;
    if (n.includes('colonial')) perfil = 'colonial';
    else if (n.includes('cresta baja') || /\btcb/.test(n)) perfil = 'baja';
    else if (n.includes('trapezoidal') || n.includes('cresta alta')) perfil = 'alta';
    if (!perfil) return null;
    return {
      codigo: p.codigo, nombre, perfil, color: colorDe(n),
      ancho: parseFloat(p.anchoM) || (perfil === 'colonial' ? 1.05 : 1.10),
      largo: parseFloat(p.largoM) || 5.9,
      traslapo: TRASLAPO_LATERAL,
    };
  }

  function colorDe(n) {
    const c = (hex, extra) => Object.assign({ hex }, extra || {});
    if (n.includes('transparente')) return c(0xd8ecf2, { opacidad: 0.35, nombre: 'Transparente' });
    if (n.includes('traslucida') || n.includes('traslúcida')) return c(0xf3f1e6, { opacidad: 0.62, nombre: 'Traslúcida' });
    if (n.includes('terracota')) return c(0xa9482a, { nombre: 'Terracota' });
    if (n.includes('naranja')) return c(0xd36a2c, { nombre: 'Naranja' });
    if (n.includes('negra') || n.includes('negro')) return c(0x2a2a2c, { nombre: 'Negra' });
    if (n.includes('azul')) return c(0x2c5da3, { nombre: 'Azul' });
    if (n.includes('verde')) return c(0x2f7a4c, { nombre: 'Verde' });
    if (n.includes('roja') || n.includes('rojo')) return c(0xa3241d, { nombre: 'Roja' });
    if (n.includes('blanca') || n.includes('blanco')) return c(0xeeede8, { nombre: 'Blanca' });
    if (n.includes('gris')) return c(0x8d9196, { nombre: 'Gris' });
    return c(0xa9482a, { nombre: 'Terracota' });
  }

  // Alto del perfil (m) según la posición a lo ancho de la teja.
  // El periodo se ajusta para que el traslapo lateral encaje onda con onda.
  function perfilTeja(teja) {
    const u = teja.ancho - teja.traslapo;
    if (teja.perfil === 'colonial') {
      const p = u / 5, A = 0.058;
      return { p, f: (x) => A * Math.pow(Math.sin(Math.PI * fr(x / p)), 1.6) };
    }
    const baja = teja.perfil === 'baja';
    const p = u / (baja ? 8 : 5);
    const A = baja ? 0.024 : 0.042;
    const arriba = p * (baja ? 0.22 : 0.24), flanco = p * (baja ? 0.16 : 0.18);
    return {
      p,
      f: (x) => {
        const d = Math.abs(fr(x / p) * p - p / 2);
        if (d <= arriba / 2) return A;
        if (d <= arriba / 2 + flanco) return A * (1 - (d - arriba / 2) / flanco);
        return 0;
      },
      quiebres: (x0) => {
        const c = x0 + p / 2;
        return [c - arriba / 2 - flanco, c - arriba / 2, c + arriba / 2, c + arriba / 2 + flanco];
      },
    };
  }

  function geometriaTeja(teja, largo) {
    const clave = teja.perfil + '|' + teja.ancho + '|' + largo.toFixed(3);
    if (cacheGeo.has(clave)) return cacheGeo.get(clave);
    const prof = perfilTeja(teja);
    let xs = [];
    const pasos = teja.perfil === 'colonial' ? 22 : 6;
    for (let x0 = 0; x0 < teja.ancho + 1e-6; x0 += prof.p) {
      for (let k = 0; k < pasos; k++) xs.push(x0 + (k / pasos) * prof.p);
      if (prof.quiebres) xs.push(...prof.quiebres(x0));
    }
    xs.push(teja.ancho);
    xs = [...new Set(xs.filter((x) => x >= 0 && x <= teja.ancho + 1e-9).map((x) => +x.toFixed(5)))].sort((a, b) => a - b);

    const filas = [];
    if (teja.perfil === 'colonial') {
      const paso = 0.33, esc = 0.02;
      for (let z = 0; z < largo - 1e-6; z += paso) {
        const fin = Math.min(z + paso, largo);
        filas.push({ z, extra: 0 });
        filas.push({ z: Math.max(z + 0.01, fin - 0.012), extra: (esc * (fin - z)) / paso });
        filas.push({ z: fin - 0.0005, extra: (esc * (fin - z)) / paso, nariz: true });
      }
    } else {
      const n = Math.max(2, Math.ceil(largo / 0.5));
      for (let i = 0; i <= n; i++) filas.push({ z: (largo * i) / n, extra: 0 });
    }
    const pos = [], uv = [], idx = [];
    filas.forEach((fila) => xs.forEach((x) => {
      let y = prof.f(x) + fila.extra;
      if (fila.nariz) y -= prof.f(x) * 0.18;
      pos.push(x, y, fila.z);
      uv.push(x / teja.ancho, fila.z / largo);
    }));
    const W = xs.length;
    for (let j = 0; j < filas.length - 1; j++) {
      for (let i = 0; i < W - 1; i++) {
        const a = j * W + i, b = a + 1, c = a + W, e = c + 1;
        idx.push(a, c, b, b, c, e);
      }
    }
    const g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    g.setAttribute('uv', new THREE.Float32BufferAttribute(uv, 2));
    g.setIndex(idx);
    g.computeVertexNormals();
    cacheGeo.set(clave, g);
    return g;
  }

  function materialTeja(teja) {
    const clave = teja.color.hex + '|' + (teja.color.opacidad || 1);
    if (cacheMat.has(clave)) return cacheMat.get(clave);
    const op = teja.color.opacidad;
    const m = new THREE.MeshPhysicalMaterial({
      color: teja.color.hex, roughness: op ? 0.15 : 0.42, metalness: 0,
      clearcoat: op ? 0.6 : 0.35, clearcoatRoughness: 0.35, side: THREE.DoubleSide,
      transparent: !!op, opacity: op || 1, depthWrite: !op,
    });
    cacheMat.set(clave, m);
    return m;
  }

  function materialRayosX(teja) {
    const clave = 'rx|' + teja.color.hex;
    if (cacheMat.has(clave)) return cacheMat.get(clave);
    const m = new THREE.MeshStandardMaterial({ color: teja.color.hex, roughness: 0.5, transparent: true, opacity: 0.3, depthWrite: false, side: THREE.DoubleSide });
    cacheMat.set(clave, m);
    return m;
  }

  function caballete(teja, largo, y, mat) {
    const r = teja.perfil === 'colonial' ? 0.16 : 0.13;
    const m = new THREE.Mesh(new THREE.CylinderGeometry(r, r, largo + 0.12, 28, 1, true, -Math.PI / 2, Math.PI), mat);
    m.rotation.z = Math.PI / 2;
    m.rotation.x = -Math.PI / 2;
    m.scale.set(1, 1, 0.55);
    m.position.set(0, y + 0.03, 0);
    m.castShadow = true;
    return m;
  }

  /* ------------------------------------------------------------------ */
  /* Estructura: cerchas y correas                                      */
  /* ------------------------------------------------------------------ */
  // Punto sobre el faldón: t metros bajando desde arriba, "bajo" metros por debajo de las tejas.
  function puntoFaldon(d, l, t, bajo) {
    const s = Math.sin(d.ang), c = Math.cos(d.ang);
    return { z: l.zTop + l.s * (t * c - s * bajo), y: l.yTop - t * s - c * bajo };
  }

  function barra(a, b, grosor, alto, mat) {
    const va = new THREE.Vector3(a.x, a.y, a.z), vb = new THREE.Vector3(b.x, b.y, b.z);
    const m = new THREE.Mesh(new THREE.BoxGeometry(grosor, alto, va.distanceTo(vb)), mat);
    m.position.copy(va).add(vb).multiplyScalar(0.5);
    m.lookAt(vb);
    m.castShadow = m.receiveShadow = true;
    return m;
  }

  function estructura(d, conCasa) {
    const g = new THREE.Group();
    const caja = (w, h, l, mat) => { const m = new THREE.Mesh(new THREE.BoxGeometry(w, h, l), mat); m.castShadow = m.receiveShadow = true; return m; };

    // Correas: a lo largo de toda la casa, cada "pasoCorrea" bajando por el faldón
    d.lados.forEach((l) => {
      for (let i = 0; i < l.nCorreas; i++) {
        const p = puntoFaldon(d, l, 0.05 + i * l.pasoCorrea, 0.035);
        const m = caja(d.cubierto, 0.06, 0.05, metal);
        m.position.set(0, p.y, p.z);
        m.rotation.x = l.s * d.ang;
        g.add(m);
      }
    });

    // Cerchas cada "pasoCercha" a lo largo de la casa
    const c = d.casa;
    for (let i = 0; i < d.nCerchas; i++) {
      const x = c.x0 + 0.06 + ((c.x1 - c.x0 - 0.12) * i) / (d.nCerchas - 1);
      const P = (z, y) => ({ x, y, z });
      if (d.tipo === 'dos') {
        const [A, B] = d.lados;
        const cum = puntoFaldon(d, A, 0, 0.13);
        const ea = puntoFaldon(d, A, A.S, 0.13), eb = puntoFaldon(d, B, B.S, 0.13);
        g.add(barra(P(cum.z, cum.y), P(ea.z, ea.y), 0.06, 0.12, madera));      // par lado A
        g.add(barra(P(cum.z, cum.y), P(eb.z, eb.y), 0.06, 0.12, madera));      // par lado B
        g.add(barra(P(c.zF - 0.08, c.hF), P(c.zB + 0.08, c.hB), 0.06, 0.12, madera)); // tirante
        const yTir = c.hB + ((c.hF - c.hB) * (0 - c.zB)) / (c.zF - c.zB);
        g.add(barra(P(0, yTir), P(cum.z, cum.y), 0.06, 0.1, madera));           // pendolón
        const mA = puntoFaldon(d, A, A.lado / Math.cos(d.ang) / 2, 0.13), mB = puntoFaldon(d, B, B.lado / Math.cos(d.ang) / 2, 0.13);
        g.add(barra(P(0, yTir), P(mA.z, mA.y), 0.05, 0.08, madera));           // diagonales
        g.add(barra(P(0, yTir), P(mB.z, mB.y), 0.05, 0.08, madera));
      } else {
        const l = d.lados[0];
        const top = puntoFaldon(d, l, 0, 0.13), bot = puntoFaldon(d, l, l.S, 0.13);
        g.add(barra(P(top.z, top.y), P(bot.z, bot.y), 0.06, 0.12, madera));    // par
        g.add(barra(P(c.zB + 0.08, c.hF), P(c.zF - 0.08, c.hF), 0.06, 0.12, madera)); // tirante
        const yRoof = (z) => l.yTop - (z - l.zTop) * Math.tan(d.ang) - 0.15;
        const zm = (c.zB + c.zF) / 2;
        [c.zB + 0.08, zm].forEach((z) => g.add(barra(P(z, c.hF), P(z, yRoof(z)), 0.05, 0.08, madera)));
        g.add(barra(P(zm, c.hF), P(c.zB + 0.08, yRoof(c.zB + 0.08)), 0.05, 0.08, madera));
      }
      // Sin casa: columnas bajo los muros para que el techo no flote
      if (!conCasa) {
        [[c.zF - 0.08, c.hF], [c.zB + 0.08, c.hB]].forEach(([z, h]) => {
          const col = caja(0.12, h, 0.12, madera);
          col.position.set(x, h / 2, z);
          g.add(col);
        });
      }
    }
    return g;
  }

  /* ------------------------------------------------------------------ */
  /* Casa                                                               */
  /* ------------------------------------------------------------------ */
  function construirCasa(c) {
    const g = new THREE.Group();
    const t = 0.15;
    const pared = new THREE.MeshStandardMaterial({ color: 0xf1e7d8, roughness: 0.92 });
    const zocalo = new THREE.MeshStandardMaterial({ color: 0x8c3b22, roughness: 0.9 });
    const marco = new THREE.MeshStandardMaterial({ color: 0x3b2a21, roughness: 0.6 });
    const vidrio = new THREE.MeshPhysicalMaterial({ color: 0x8fb4c9, roughness: 0.05, metalness: 0.1, transparent: true, opacity: 0.55 });
    const puertaMat = new THREE.MeshStandardMaterial({ color: 0x6b3f22, roughness: 0.7 });
    const largo = c.x1 - c.x0, fondo = c.zF - c.zB;

    const placa = new THREE.Mesh(new THREE.BoxGeometry(largo + 0.4, 0.12, fondo + 0.4), new THREE.MeshStandardMaterial({ color: 0xbfb6aa, roughness: 1 }));
    placa.position.set((c.x0 + c.x1) / 2, 0.06, (c.zF + c.zB) / 2);
    placa.receiveShadow = placa.castShadow = true;
    g.add(placa);

    const huecos = (l, alto, conPuerta) => {
      const hs = [];
      const nVent = Math.max(0, Math.floor((l - (conPuerta ? 1.6 : 0)) / 2.6));
      const slots = nVent + (conPuerta ? 1 : 0);
      const paso = l / (slots + 1);
      const puertaEn = conPuerta ? Math.ceil(slots / 2) : -1;
      for (let i = 1; i <= slots; i++) {
        const cx = paso * i;
        if (i === puertaEn) hs.push({ tipo: 'puerta', x: cx - 0.45, y: 0.12, w: 0.9, h: Math.min(2.1, alto - 0.3) });
        else if (alto > 1.9) { const w = Math.min(1.2, paso - 0.4); hs.push({ tipo: 'ventana', x: cx - w / 2, y: 1.0, w, h: Math.min(1.0, alto - 1.3) }); }
      }
      return hs.filter((h) => h.w > 0.3 && h.h > 0.3);
    };

    const muro = (contorno, hs) => {
      const s = new THREE.Shape(contorno.map(([u, v]) => new THREE.Vector2(u, v)));
      hs.forEach((h) => {
        const p = new THREE.Path();
        p.moveTo(h.x, h.y); p.lineTo(h.x + h.w, h.y); p.lineTo(h.x + h.w, h.y + h.h); p.lineTo(h.x, h.y + h.h); p.lineTo(h.x, h.y);
        s.holes.push(p);
      });
      const grupo = new THREE.Group();
      const m = new THREE.Mesh(new THREE.ExtrudeGeometry(s, { depth: t, bevelEnabled: false }), pared);
      m.castShadow = m.receiveShadow = true;
      grupo.add(m);
      const ancho = contorno.reduce((a, p) => Math.max(a, p[0]), 0);
      const zl = new THREE.Mesh(new THREE.BoxGeometry(ancho, 0.35, t + 0.03), zocalo);
      zl.position.set(ancho / 2, 0.295, t / 2);
      grupo.add(zl);
      hs.forEach((h) => {
        if (h.tipo === 'ventana') {
          const v = new THREE.Mesh(new THREE.BoxGeometry(h.w, h.h, 0.02), vidrio);
          v.position.set(h.x + h.w / 2, h.y + h.h / 2, t / 2);
          const parte = new THREE.Mesh(new THREE.BoxGeometry(0.04, h.h, t + 0.02), marco);
          parte.position.copy(v.position);
          const alf = new THREE.Mesh(new THREE.BoxGeometry(h.w + 0.1, 0.05, t + 0.12), marco);
          alf.position.set(h.x + h.w / 2, h.y - 0.025, t / 2);
          grupo.add(v, parte, alf);
        } else {
          const p = new THREE.Mesh(new THREE.BoxGeometry(h.w, h.h, 0.05), puertaMat);
          p.position.set(h.x + h.w / 2, h.y + h.h / 2, t * 0.7);
          p.castShadow = true;
          const pomo = new THREE.Mesh(new THREE.SphereGeometry(0.035, 12, 8), new THREE.MeshStandardMaterial({ color: 0xd4af37, metalness: 0.8, roughness: 0.3 }));
          pomo.position.set(h.x + h.w - 0.12, h.y + 1.0, t + 0.04);
          grupo.add(p, pomo);
        }
      });
      return grupo;
    };

    // Muro del frente (+Z, con puerta) y del fondo (−Z)
    const frenteM = muro([[0, 0], [largo, 0], [largo, c.hF], [0, c.hF]], huecos(largo, c.hF, true));
    frenteM.position.set(c.x0, 0, c.zF - t);
    const fondoM = muro([[0, 0], [largo, 0], [largo, c.hB], [0, c.hB]], huecos(largo, c.hB, false));
    fondoM.position.set(c.x0, 0, c.zB);
    g.add(frenteM, fondoM);

    // Culatas (laterales). u va desde el frente hacia el fondo.
    const prof = fondo - 2 * t;
    const culata = c.tipo === 'dos'
      ? [[0, 0], [prof, 0], [prof, c.hB], [c.zF - t, c.yCumbrera - 0.1], [0, c.hF]]
      : [[0, 0], [prof, 0], [prof, c.hB], [0, c.hF]];
    [c.x0, c.x1 - t].forEach((x, i) => {
      const lado = muro(culata, i === 0 ? huecos(prof, Math.min(c.hF, c.hB), false) : []);
      lado.rotation.y = Math.PI / 2;
      lado.position.set(x, 0, c.zF - t);
      g.add(lado);
    });
    return g;
  }

  /* ------------------------------------------------------------------ */
  /* Cotas                                                              */
  /* ------------------------------------------------------------------ */
  function construirCotas(d) {
    const g = new THREE.Group();
    const lineaMat = new THREE.LineBasicMaterial({ color: 0x16110e, depthTest: false, transparent: true, opacity: 0.85 });
    const v = (x, y, z) => new THREE.Vector3(x, y, z);
    const linea = (a, b, txt, off) => {
      const dir = new THREE.Vector3().subVectors(b, a).normalize();
      const t = (Math.abs(dir.y) > 0.9 ? v(1, 0, 0) : v(0, 1, 0)).multiplyScalar(0.15);
      const geo = new THREE.BufferGeometry().setFromPoints([a, b, a.clone().add(t), a.clone().sub(t), b.clone().add(t), b.clone().sub(t)]);
      const l = new THREE.LineSegments(geo, lineaMat);
      l.renderOrder = 10;
      g.add(l);
      const et = etiqueta(txt);
      et.position.copy(a).add(b).multiplyScalar(0.5).add(off || v(0, 0.3, 0));
      g.add(et);
    };
    const c = d.casa;
    const pre = d.modo === 'techo' ? 'Casa ' : '';
    linea(v(c.x0, 0.05, c.zF + 0.6), v(c.x1, 0.05, c.zF + 0.6), pre + (pre ? 'largo ' : 'Largo ') + m2(d.L) + ' m', v(0, 0.35, 0.2));
    if (d.modo === 'techo') {
      const lf = d.lados[0], y = lf.yTop - lf.S * Math.sin(d.ang) - 0.3;
      linea(v(-d.frente / 2, y, lf.zEave + 0.15), v(d.frente / 2, y, lf.zEave + 0.15), 'Techo largo ' + m2(d.medida.L) + ' m', v(0, -0.4, 0.2));
    }
    if (d.tipo === 'dos') {
      linea(v(c.x1 + 0.6, 0.05, 0), v(c.x1 + 0.6, 0.05, c.zF), pre + 'Lado A ' + m2(d.lados[0].lado) + ' m', v(0.5, 0.35, 0));
      linea(v(c.x1 + 0.6, 0.05, c.zB), v(c.x1 + 0.6, 0.05, 0), pre + 'Lado B ' + m2(d.lados[1].lado) + ' m', v(0.5, 0.35, 0));
      linea(v(c.x0 - 0.5, 0, 0), v(c.x0 - 0.5, d.yCumbrera, 0), 'Cumbrera ' + m2(d.yCumbrera) + ' m', v(-0.9, 0, 0));
    } else {
      linea(v(c.x1 + 0.6, 0.05, c.zB), v(c.x1 + 0.6, 0.05, c.zF), pre + (pre ? 'ancho ' : 'Ancho ') + m2(d.ancho) + ' m', v(0.5, 0.35, 0));
      linea(v(c.x0 - 0.5, 0, c.zB), v(c.x0 - 0.5, c.hB, c.zB), 'Muro alto ' + m2(c.hB) + ' m', v(-0.9, 0, 0));
    }
    const l = d.lados[0];
    const a = puntoFaldon(d, l, 0, -0.25), b = puntoFaldon(d, l, l.S, -0.25);
    linea(v(-d.cubierto / 2 - 0.3, a.y, a.z), v(-d.cubierto / 2 - 0.3, b.y, b.z), 'Teja ' + m2(l.S) + ' m', v(-0.6, 0.35, 0));
    return g;
  }

  function etiqueta(txt) {
    const cv = document.createElement('canvas');
    const ctx = cv.getContext('2d');
    const fs = 44;
    ctx.font = `700 ${fs}px Manrope, system-ui, sans-serif`;
    cv.width = Math.ceil(ctx.measureText(txt).width) + 36; cv.height = fs + 28;
    ctx.font = `700 ${fs}px Manrope, system-ui, sans-serif`;
    ctx.fillStyle = 'rgba(22,17,14,0.86)';
    redondeado(ctx, 0, 0, cv.width, cv.height, 16); ctx.fill();
    ctx.fillStyle = '#fff';
    ctx.textBaseline = 'middle';
    ctx.fillText(txt, 18, cv.height / 2 + 2);
    const tex = new THREE.CanvasTexture(cv);
    tex.colorSpace = THREE.SRGBColorSpace;
    const s = new THREE.Sprite(new THREE.SpriteMaterial({ map: tex, depthTest: false, transparent: true }));
    s.renderOrder = 11;
    s.userData.aspecto = cv.width / cv.height;
    s.scale.set(0.42 * s.userData.aspecto, 0.42, 1);
    return s;
  }

  /* ------------------------------------------------------------------ */
  /* Panel de resultados                                                */
  /* ------------------------------------------------------------------ */
  function actualizarPanel(d) {
    $('sim3dGradosTxt').textContent = Math.round(Math.tan(d.ang) * 100) + ' % de pendiente';
    $('sim3dLados').classList.toggle('d-none', d.tipo !== 'dos');
    const hex = '#' + d.teja.color.hex.toString(16).padStart(6, '0');

    const filas = [
      ['Teja', `<span class="sim3d-chip" style="background:${hex}"></span>${esc(d.teja.color.nombre)}`],
      ['Ancho útil por teja', m2(d.util) + ' m'],
      ['Tejas a lo largo', `${d.n} (cubren ${m2(d.cubierto)} m)`],
    ];
    d.lados.forEach((l) => {
      const piezasTxt = l.piezas.length === 1 ? m2(l.S) + ' m' : l.piezas.map(m2).join(' + ') + ' m';
      filas.push([esc(l.nombre), `${l.n} tejas de ${piezasTxt}`]);
    });
    if (d.modo === 'techo') filas.push(['Casa (muros), aprox.', m2(d.L) + ' × ' + m2(d.ancho) + ' m']);
    filas.push(['Altura a la cumbrera', m2(d.yCumbrera) + ' m']);
    if (d.tipo === 'dos' && Math.abs(d.lados[0].hMuro - d.lados[1].hMuro) > 0.01) {
      filas.push(['Altura muros A / B', m2(d.lados[0].hMuro) + ' / ' + m2(d.lados[1].hMuro) + ' m']);
    }
    if (d.tipo === 'una') filas.push(['Muro bajo / alto', m2(d.casa.hF) + ' / ' + m2(d.casa.hB) + ' m']);
    filas.push(['Área de techo', m2(d.area) + ' m²']);
    $('sim3dDatos').innerHTML = '<dl>' + filas.map(([a, b]) => `<dt>${a}</dt><dd>${b}</dd>`).join('') + '</dl>';

    const est = [
      ['Cerchas', `${d.nCerchas} (cada ${m2(d.pasoCercha)} m)`],
      ...d.lados.map((l) => ['Correas' + (d.tipo === 'dos' ? ' lado ' + l.id : ''), `${l.nCorreas} (cada ${m2(l.pasoCorrea)} m)`]),
      ['Total correas', `${d.totalCorreas} de ${m2(d.cubierto)} m = ${m2(d.metrosCorrea)} m`],
    ];
    $('sim3dEstructuraDatos').innerHTML = '<dl>' + est.map(([a, b]) => `<dt>${a}</dt><dd>${b}</dd>`).join('') + '</dl>';

    $('sim3dCortes').innerHTML = d.cortes.map((p) => `<span class="badge bg-light text-dark border me-1 mb-1 fs-6">${p.cantidad} × ${m2(p.largo)} m</span>`).join('')
      + `<div class="small text-muted mt-1">De láminas de ${m2(d.base)} m. El plan de cortes dice cuántas comprar y cómo cortarlas.</div>`;

    const notas = [];
    if (notaOrigen) notas.push(notaOrigen);
    if ((d.ang * 180) / Math.PI < 10) notas.push('Ojo: con menos de 10° el agua puede empozarse; se recomiendan 13°.');
    if (d.lados.some((l) => l.piezas.length > 1)) notas.push(`El faldón es más largo que la lámina de ${m2(d.base)} m: se empalman con 20 cm de traslapo.`);
    notas.push(d.modo === 'techo'
      ? 'Las medidas son del techo: el ancho de cada lado es el largo de la teja. La casa se dibuja quitando el alero.'
      : 'Las medidas son de la casa en el piso: se suma el alero y se corrige por la inclinación.');
    notas.push('Traslapo lateral de 10 cm.');
    $('sim3dNota').textContent = notas.join(' ');
  }

  /* ------------------------------------------------------------------ */
  /* Enviar al Plan de Cortes                                           */
  /* ------------------------------------------------------------------ */
  const form = $('sim3dForm');
  if (form) {
    form.addEventListener('submit', () => {
      const d = calcular();
      const cont = $('sim3dOcultos');
      cont.innerHTML = '';
      const add = (name, value) => {
        const i = document.createElement('input');
        i.type = 'hidden'; i.name = name; i.value = value;
        cont.appendChild(i);
      };
      add('laminaBase', d.base.toFixed(2));
      d.cortes.forEach((p) => { add('largos', p.largo.toFixed(2)); add('cantidades', p.cantidad); });
      add('casaTeja', d.teja.codigo); add('casaTipo', d.tipo); add('casaModo', d.modo);
      add('casaLargo', ctl.largo()); add('casaAncho', ctl.ancho());
      add('casaLadoA', ctl.ladoA()); add('casaLadoB', ctl.ladoB());
      add('casaGrados', ctl.grados()); add('casaAlero', d.alero); add('casaMuro', d.hMuro);
      add('casaCorreas', ctl.correas()); add('casaCerchas', ctl.cerchas());
    });
  }

  /* ------------------------------------------------------------------ */
  /* Cámara, vistas y bucle                                             */
  /* ------------------------------------------------------------------ */
  function vista(cual) {
    if (!dims) return;
    const r = dims.r, yc = dims.yCumbrera;
    const objetivo = new THREE.Vector3(0, yc * 0.45, dims.zc);
    const pos = {
      '3d': new THREE.Vector3(r * 1.0, yc + r * 0.32, r * 1.3 + dims.zc),
      frente: new THREE.Vector3(0, yc * 0.6, r * 1.7 + dims.zc),
      lado: new THREE.Vector3(r * 1.7, yc * 0.6, dims.zc + 0.001),
      arriba: new THREE.Vector3(0, r * 2.1, dims.zc + 0.001),
    }[cual];
    if (!pos) return;
    // En pantallas angostas (celular) alejar la cámara para que quepa todo
    const k = camera.aspect < 1.2 ? Math.min(2.2, 1.2 / camera.aspect) : 1;
    pos.sub(objetivo).multiplyScalar(k).add(objetivo);
    animarCamara(pos, objetivo);
  }

  let anim = null;
  function animarCamara(pos, obj) {
    const p0 = camera.position.clone(), t0 = controls.target.clone();
    const inicio = performance.now(), dur = 650;
    anim = (ahora) => {
      const k = Math.min(1, (ahora - inicio) / dur);
      const e = k < 0.5 ? 2 * k * k : 1 - Math.pow(-2 * k + 2, 2) / 2;
      camera.position.lerpVectors(p0, pos, e);
      controls.target.lerpVectors(t0, obj, e);
      if (k >= 1) anim = null;
    };
  }

  function ajustarTamano() {
    const w = visor.clientWidth, h = visor.clientHeight;
    if (!w || !h) return;
    renderer.setSize(w, h, false);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
  }
  new ResizeObserver(ajustarTamano).observe(visor);

  function bucle(ahora) {
    if (anim) anim(ahora);
    controls.update();
    if (medidas && medidas.visible) {
      medidas.children.forEach((o) => {
        if (o.isSprite) {
          const s = clamp(camera.position.distanceTo(o.position) * 0.035, 0.25, 3);
          o.scale.set(s * o.userData.aspecto, s, 1);
        }
      });
    }
    renderer.render(scene, camera);
    requestAnimationFrame(bucle);
  }

  /* ------------------------------------------------------------------ */
  /* Eventos                                                            */
  /* ------------------------------------------------------------------ */
  let enCola = false, encuadrar = false;
  const reconstruir = (reencuadrar) => {
    encuadrar = encuadrar || reencuadrar === true;
    if (enCola) return;
    enCola = true;
    requestAnimationFrame(() => { enCola = false; const e = encuadrar; encuadrar = false; construir(e); });
  };
  selTeja.addEventListener('change', () => reconstruir());
  document.querySelectorAll('input[name="sim3dTipo"]').forEach((r) => r.addEventListener('change', () => reconstruir(true)));
  document.querySelectorAll('input[name="sim3dModo"]').forEach((r) => r.addEventListener('change', () => { textosModo(); reconstruir(true); }));
  function textosModo() {
    const techo = ctl.modo() === 'techo';
    $('sim3dLargoLbl').textContent = techo ? 'Largo del techo (m)' : 'Largo de la casa (m)';
    $('sim3dAnchoLbl').textContent = techo ? 'Ancho del techo (m)' : 'Ancho de la casa (m)';
    $('sim3dLadoALbl').textContent = techo ? 'Lado A, largo teja (m)' : 'Lado A, frente (m)';
    $('sim3dLadoBLbl').textContent = techo ? 'Lado B, largo teja (m)' : 'Lado B, atrás (m)';
    $('sim3dLadosAyuda').textContent = techo
      ? 'Cada lado se mide sobre el techo, de la cumbrera al borde: es el largo de la teja.'
      : 'Cada lado se mide en el piso, del muro hasta la línea de la cumbrera.';
    $('sim3dModoAyuda').textContent = techo
      ? 'El ancho del techo es el largo de la teja (de arriba hasta el borde). No se le suma nada.'
      : 'Se suma el alero y se corrige por la inclinación para sacar el largo de la teja.';
  }
  textosModo();
  ['sim3dMuro', 'sim3dAlero', 'sim3dCorreas', 'sim3dCerchas', 'sim3dLargo'].forEach((id) => $(id).addEventListener('input', () => reconstruir()));
  ['sim3dLargo', 'sim3dAncho'].forEach((id) => $(id).addEventListener('change', () => reconstruir(true)));
  // El ancho total y cada lado se mantienen sincronizados
  $('sim3dAncho').addEventListener('input', () => {
    const a = num('sim3dAncho', 6);
    fijar('sim3dLadoA', a / 2); fijar('sim3dLadoB', a / 2);
    reconstruir();
  });
  $('sim3dLadoA').addEventListener('input', () => { fijar('sim3dLadoB', Math.max(0.3, num('sim3dAncho', 6) - num('sim3dLadoA', 3))); reconstruir(); });
  $('sim3dLadoB').addEventListener('input', () => { fijar('sim3dLadoA', Math.max(0.3, num('sim3dAncho', 6) - num('sim3dLadoB', 3))); reconstruir(); });
  $('sim3dGrados').addEventListener('input', () => { $('sim3dGradosRange').value = num('sim3dGrados', 13); reconstruir(); });
  $('sim3dGradosRange').addEventListener('input', () => { $('sim3dGrados').value = $('sim3dGradosRange').value; reconstruir(); });
  $('sim3dCasa').addEventListener('change', () => reconstruir());
  $('sim3dEstructura').addEventListener('change', () => reconstruir());
  $('sim3dMedidas').addEventListener('change', () => { if (medidas) medidas.visible = ctl.medidas(); });
  document.querySelectorAll('#sim3d [data-vista]').forEach((b) => b.addEventListener('click', () => vista(b.dataset.vista)));
  $('sim3dFoto').addEventListener('click', () => {
    renderer.render(scene, camera);
    const a = document.createElement('a');
    a.href = canvas.toDataURL('image/png');
    a.download = 'techo-3d-bodegazo.png';
    a.click();
  });
  $('sim3dPantalla').addEventListener('click', () => {
    if (document.fullscreenElement) document.exitFullscreen();
    else if (visor.requestFullscreen) visor.requestFullscreen();
  });

  ajustarTamano();
  camera.position.set(14, 8, 16);
  construir(true);
  $('sim3dCargando').classList.add('d-none');
  requestAnimationFrame(bucle);

  /* ------------------------------------------------------------------ */
  /* Utilidades                                                         */
  /* ------------------------------------------------------------------ */
  function fr(v) { return v - Math.floor(v); }
  function clamp(v, a, b) { return Math.min(b, Math.max(a, v)); }
  function m2(v) { return (Math.round(v * 100) / 100).toFixed(2); }
  function esc(s) { return String(s).replace(/[&<>"]/g, (ch) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[ch])); }
  function redondeado(ctx, x, y, w, h, r) {
    ctx.beginPath();
    ctx.moveTo(x + r, y); ctx.arcTo(x + w, y, x + w, y + h, r); ctx.arcTo(x + w, y + h, x, y + h, r);
    ctx.arcTo(x, y + h, x, y, r); ctx.arcTo(x, y, x + w, y, r); ctx.closePath();
  }
  function liberar(obj) {
    const geos = new Set(cacheGeo.values()), mats = new Set([...cacheMat.values(), madera, metal]);
    obj.traverse((o) => {
      if (o.geometry && !geos.has(o.geometry)) o.geometry.dispose();
      if (o.material && !mats.has(o.material)) { if (o.material.map) o.material.map.dispose(); o.material.dispose(); }
    });
  }
  function cielo() {
    const cv = document.createElement('canvas');
    cv.width = 4; cv.height = 256;
    const ctx = cv.getContext('2d');
    const gr = ctx.createLinearGradient(0, 0, 0, 256);
    gr.addColorStop(0, '#6fa3d6'); gr.addColorStop(0.55, '#bfd8ea'); gr.addColorStop(1, '#eef1ea');
    ctx.fillStyle = gr; ctx.fillRect(0, 0, 4, 256);
    const t = new THREE.CanvasTexture(cv);
    t.colorSpace = THREE.SRGBColorSpace;
    return t;
  }
  function texturaPasto() {
    const cv = document.createElement('canvas');
    cv.width = cv.height = 256;
    const ctx = cv.getContext('2d');
    ctx.fillStyle = '#7f9f5f'; ctx.fillRect(0, 0, 256, 256);
    for (let i = 0; i < 5000; i++) {
      const v = 90 + Math.random() * 70;
      ctx.fillStyle = `rgba(${v * 0.75 | 0},${v | 0},${v * 0.55 | 0},0.35)`;
      ctx.fillRect(Math.random() * 256, Math.random() * 256, 2, 2);
    }
    const t = new THREE.CanvasTexture(cv);
    t.wrapS = t.wrapT = THREE.RepeatWrapping;
    t.repeat.set(60, 60);
    t.colorSpace = THREE.SRGBColorSpace;
    return t;
  }
}
