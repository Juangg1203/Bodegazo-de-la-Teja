/*
 * Pantallas "Ventas del cuaderno" y "Facturas de ingreso":
 *  1) achica la foto en el navegador antes de subirla (sube más rápido y
 *     gasta menos del cupo gratuito de lectura);
 *  2) arma la tabla de revisión con los renglones leídos, para corregir
 *     antes de guardar.
 */
(function () {
  'use strict';

  // ---------- 1) Subida de la foto ----------
  function prepararSubida(form) {
    var input = form.querySelector('input[type=file]');
    var vista = form.querySelector('[data-vista-previa]');
    var boton = form.querySelector('button[type=submit]');
    if (!input) return;

    input.addEventListener('change', function () {
      if (!input.files.length || !vista) return;
      var url = URL.createObjectURL(input.files[0]);
      vista.innerHTML = '<img src="' + url + '" alt="Foto seleccionada" class="img-fluid rounded border" style="max-height:320px">';
      if (boton) boton.disabled = false;
    });

    form.addEventListener('submit', function (ev) {
      if (form.dataset.listo === '1' || !input.files.length) return;
      ev.preventDefault();
      if (boton) {
        boton.disabled = true;
        boton.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Leyendo la foto… (puede tardar unos segundos)';
      }
      achicar(input.files[0], 1800, 0.85).then(function (archivo) {
        try {
          var dt = new DataTransfer();
          dt.items.add(archivo);
          input.files = dt.files;
        } catch (e) { /* navegador viejo: se sube la original */ }
      }).catch(function () { /* si no se pudo achicar, se sube la original */ })
        .then(function () {
          form.dataset.listo = '1';
          form.submit();
        });
    });
  }

  function achicar(archivo, maxLado, calidad) {
    return new Promise(function (resolver, rechazar) {
      if (!/^image\/(jpeg|png|webp)$/.test(archivo.type)) { rechazar(); return; }
      var img = new Image();
      img.onload = function () {
        var escala = Math.min(1, maxLado / Math.max(img.width, img.height));
        var lienzo = document.createElement('canvas');
        lienzo.width = Math.round(img.width * escala);
        lienzo.height = Math.round(img.height * escala);
        lienzo.getContext('2d').drawImage(img, 0, 0, lienzo.width, lienzo.height);
        lienzo.toBlob(function (blob) {
          if (!blob) { rechazar(); return; }
          resolver(new File([blob], 'foto.jpg', { type: 'image/jpeg' }));
        }, 'image/jpeg', calidad);
      };
      img.onerror = rechazar;
      img.src = URL.createObjectURL(archivo);
    });
  }

  document.querySelectorAll('form[data-subir-foto]').forEach(prepararSubida);

  // ---------- 2) Tabla de revisión ----------
  var pesos = new Intl.NumberFormat('es-CO', { maximumFractionDigits: 0 });

  function leerJson(id) {
    var el = document.getElementById(id);
    if (!el) return null;
    try { return JSON.parse(el.textContent); } catch (e) { return null; }
  }

  function escapar(t) {
    return String(t == null ? '' : t).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  function iniciarRevision(contenedor) {
    var modo = contenedor.dataset.modo; // "venta" o "factura"
    var campoPrecio = modo === 'venta' ? 'precioUnitario' : 'costoUnitario';
    var catalogo = leerJson('catalogoJson') || [];
    var renglones = leerJson('lecturaJson') || [];
    var porId = {};
    catalogo.forEach(function (p) { porId[p.id] = p; });
    catalogo.sort(function (a, b) { return a.nombre.localeCompare(b.nombre, 'es'); });

    var opciones = '<option value="">— Elige el producto —</option>' +
      (modo === 'venta' ? '<option value="-1">Otro producto (no está en el catálogo)</option>' : '') +
      catalogo.map(function (p) {
        return '<option value="' + p.id + '">' + escapar(p.nombre) + ' (' + escapar(p.codigo) + ')</option>';
      }).join('');
    var pagos = ['EFECTIVO', 'NEQUI', 'DAVIPLATA', 'TRANSFERENCIA', 'TARJETA'];

    var cuerpo = contenedor.querySelector('tbody');
    var totalEl = contenedor.querySelector('[data-total]');
    var form = contenedor.closest('form');

    function agregar(r) {
      r = r || {};
      var tr = document.createElement('tr');
      if (r.dudoso) tr.classList.add('table-warning');
      tr.innerHTML =
        '<td class="small text-muted" style="min-width:130px;max-width:170px">' +
          (r.descripcion ? '“' + escapar(r.descripcion) + '”' : '<span class="fst-italic">escrito a mano</span>') +
          (r.dudoso ? '<div class="text-warning-emphasis fw-semibold"><i class="bi bi-eye me-1"></i>Revisar</div>' : '') +
          (r.nota ? '<div class="text-info-emphasis">' + escapar(r.nota) + '</div>' : '') +
        '</td>' +
        '<td style="min-width:200px"><select class="form-select form-select-sm" data-campo="productoId" required>' + opciones + '</select>' +
          '<div class="small mt-1" data-nota></div></td>' +
        '<td style="min-width:80px;width:90px"><input type="number" step="0.01" min="0.01" class="form-control form-control-sm" data-campo="cantidad" required></td>' +
        '<td style="min-width:140px"><div class="input-group input-group-sm"><span class="input-group-text">$</span>' +
          '<input type="number" step="1" min="0" class="form-control" data-campo="' + campoPrecio + '" required></div></td>' +
        (modo === 'venta'
          ? '<td style="min-width:120px"><select class="form-select form-select-sm" data-campo="metodoPago">' +
              pagos.map(function (m) { return '<option value="' + m + '">' + m.charAt(0) + m.slice(1).toLowerCase() + '</option>'; }).join('') +
            '</select></td>'
          : '') +
        '<td class="text-end fw-semibold text-nowrap" data-subtotal></td>' +
        '<td class="pe-3" style="width:44px"><button type="button" class="btn btn-sm btn-outline-secondary" title="Quitar renglón"><i class="bi bi-x-lg"></i></button></td>';

      var sel = tr.querySelector('select');
      var cant = tr.querySelector('[data-campo=cantidad]');
      var precio = tr.querySelector('[data-campo=' + campoPrecio + ']');
      if (r.productoId && (porId[r.productoId] || r.productoId === -1)) sel.value = r.productoId;
      var selPago = tr.querySelector('[data-campo=metodoPago]');
      if (selPago && r.metodoPago && pagos.indexOf(r.metodoPago) >= 0) selPago.value = r.metodoPago;
      if (r.cantidad != null) cant.value = r.cantidad;
      if (r.precioUnitario != null) precio.value = Math.round(r.precioUnitario);

      sel.addEventListener('change', function () {
        var p = porId[sel.value];
        if (p && !precio.value) precio.value = Math.round(modo === 'venta' ? p.precio : p.costo);
        recalcular();
      });
      cant.addEventListener('input', recalcular);
      precio.addEventListener('input', recalcular);
      tr.querySelector('button').addEventListener('click', function () { tr.remove(); recalcular(); });

      cuerpo.appendChild(tr);
    }

    function recalcular() {
      var total = 0;
      cuerpo.querySelectorAll('tr').forEach(function (tr) {
        var p = porId[tr.querySelector('select').value];
        var c = parseFloat(tr.querySelector('[data-campo=cantidad]').value) || 0;
        var v = parseFloat(tr.querySelector('[data-campo=' + campoPrecio + ']').value) || 0;
        total += c * v;
        tr.querySelector('[data-subtotal]').textContent = '$' + pesos.format(c * v);
        var nota = tr.querySelector('[data-nota]');
        if (tr.querySelector('select').value === '-1') {
          nota.innerHTML = '<span class="text-muted">Se registra la venta sin mover inventario.</span>';
        } else if (!p) {
          nota.innerHTML = '<span class="text-danger">Elige a qué producto corresponde.</span>';
        } else if (modo === 'venta') {
          var stock = parseFloat(p.stock) || 0;
          nota.innerHTML = c > stock
            ? '<span class="text-danger">Stock actual: ' + stock + ' ' + escapar(p.unidad) + ' — quedaría en negativo.</span>'
            : '<span class="text-muted">Stock: ' + stock + ' → ' + (stock - c) + ' ' + escapar(p.unidad) + '</span>';
        } else {
          var s = parseFloat(p.stock) || 0;
          nota.innerHTML = '<span class="text-muted">Stock: ' + s + ' → ' + (s + c) + ' ' + escapar(p.unidad) + '</span>';
        }
      });
      if (totalEl) totalEl.textContent = '$' + pesos.format(total);
      var vacio = contenedor.querySelector('[data-vacio]');
      if (vacio) vacio.style.display = cuerpo.children.length ? 'none' : '';
    }

    contenedor.querySelector('[data-agregar]').addEventListener('click', function () { agregar(); recalcular(); });

    // Al enviar: numerar los campos en orden (items[0], items[1]...) sin huecos.
    form.addEventListener('submit', function (ev) {
      var filas = cuerpo.querySelectorAll('tr');
      if (!filas.length) {
        ev.preventDefault();
        alert('No hay renglones para guardar. Agrega al menos uno.');
        return;
      }
      filas.forEach(function (tr, i) {
        tr.querySelectorAll('[data-campo]').forEach(function (el) {
          el.name = 'items[' + i + '].' + el.dataset.campo;
        });
      });
      var btn = form.querySelector('button[type=submit]');
      if (btn) { btn.disabled = true; btn.innerHTML = '<span class="spinner-border spinner-border-sm me-2"></span>Guardando…'; }
    });

    renglones.forEach(agregar);
    if (!renglones.length) agregar();
    recalcular();
  }

  document.querySelectorAll('[data-revision]').forEach(iniciarRevision);

  // La foto se vuelve a enviar solo si es liviana (para no pasar el límite del formulario).
  document.querySelectorAll('input[data-foto-reenvio]').forEach(function (el) {
    if (el.value.length > 1500000) el.value = '';
  });
})();
