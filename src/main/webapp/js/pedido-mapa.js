/*
 * Mapa para marcar el punto de entrega (Leaflet + mapas de OpenStreetMap, gratis).
 * - Clic en el mapa o arrastrar el marcador: guarda latitud y longitud.
 * - "Usar mi ubicación": usa la ubicación del celular/computador (si el cliente lo permite).
 * - "Buscar en el mapa": busca la dirección escrita (una consulta por clic, servicio Nominatim).
 * Si el mapa no carga (sin internet), el formulario funciona igual sin ubicación.
 */
(function () {
  var cont = document.getElementById('mapaEntrega');
  if (!cont || typeof L === 'undefined') return;

  var lat = document.getElementById('latitud');
  var lng = document.getElementById('longitud');
  var estado = document.getElementById('estadoUbicacion');
  var bodega = [parseFloat(cont.dataset.bodegaLat) || 7.1193, parseFloat(cont.dataset.bodegaLng) || -73.1227];
  var inicial = lat.value && lng.value ? [parseFloat(lat.value), parseFloat(lng.value)] : null;

  var mapa = L.map(cont, { scrollWheelZoom: false }).setView(inicial || bodega, inicial ? 16 : 13);
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
    maxZoom: 19,
    attribution: '&copy; <a href="https://www.openstreetmap.org/copyright" target="_blank" rel="noopener">OpenStreetMap</a>'
  }).addTo(mapa);

  var marcador = null;
  function poner(latlng, centrar) {
    var la = Math.round(latlng.lat * 1e7) / 1e7;
    var lo = Math.round(latlng.lng * 1e7) / 1e7;
    lat.value = la;
    lng.value = lo;
    if (!marcador) {
      marcador = L.marker([la, lo], { draggable: true }).addTo(mapa);
      marcador.on('dragend', function () { poner(marcador.getLatLng(), false); });
    } else {
      marcador.setLatLng([la, lo]);
    }
    if (centrar) mapa.setView([la, lo], 17);
    if (estado) estado.innerHTML = '<i class="bi bi-check-circle-fill text-success me-1"></i>Ubicación marcada. Puedes arrastrar el marcador para ajustarla.';
  }
  if (inicial) poner({ lat: inicial[0], lng: inicial[1] }, false);
  mapa.on('click', function (e) { poner(e.latlng, false); });

  var quitar = document.getElementById('btnQuitarUbicacion');
  if (quitar) quitar.addEventListener('click', function () {
    lat.value = ''; lng.value = '';
    if (marcador) { mapa.removeLayer(marcador); marcador = null; }
    if (estado) estado.textContent = 'Sin ubicación marcada (es opcional).';
  });

  var gps = document.getElementById('btnMiUbicacion');
  if (gps) gps.addEventListener('click', function () {
    if (!navigator.geolocation) { estado.textContent = 'Tu navegador no permite compartir la ubicación.'; return; }
    estado.textContent = 'Buscando tu ubicación...';
    navigator.geolocation.getCurrentPosition(function (pos) {
      poner({ lat: pos.coords.latitude, lng: pos.coords.longitude }, true);
    }, function () { estado.textContent = 'No pudimos leer tu ubicación. Marca el punto tocando el mapa.'; },
      { enableHighAccuracy: true, timeout: 10000 });
  });

  var buscar = document.getElementById('btnBuscarMapa');
  if (buscar) buscar.addEventListener('click', function () {
    var partes = ['direccion', 'barrio', 'ciudad', 'departamento'].map(function (id) {
      var el = document.getElementById(id); return el && el.value ? el.value.trim() : '';
    }).filter(Boolean);
    if (!partes.length) { estado.textContent = 'Escribe la dirección y la ciudad para buscarla.'; return; }
    estado.textContent = 'Buscando la dirección...';
    buscar.disabled = true;
    var url = 'https://nominatim.openstreetmap.org/search?format=json&limit=1&countrycodes=co&accept-language=es&q='
      + encodeURIComponent(partes.join(', ') + ', Colombia');
    fetch(url, { headers: { 'Accept': 'application/json' } })
      .then(function (r) { return r.json(); })
      .then(function (d) {
        if (d && d.length) {
          poner({ lat: parseFloat(d[0].lat), lng: parseFloat(d[0].lon) }, true);
          estado.innerHTML += ' <strong>Revisa que el punto quede en tu casa.</strong>';
        } else {
          estado.textContent = 'No encontramos esa dirección en el mapa. Marca el punto tocando el mapa.';
        }
      })
      .catch(function () { estado.textContent = 'No se pudo buscar ahora. Marca el punto tocando el mapa.'; })
      .finally(function () { setTimeout(function () { buscar.disabled = false; }, 1500); });
  });

  // Mostrar u ocultar los campos de dirección según el tipo de entrega.
  var bloque = document.getElementById('bloqueDireccion');
  document.querySelectorAll('input[name="tipoEntrega"]').forEach(function (r) {
    r.addEventListener('change', function () {
      var domicilio = document.querySelector('input[name="tipoEntrega"]:checked').value === 'DOMICILIO';
      bloque.classList.toggle('d-none', !domicilio);
      if (domicilio) setTimeout(function () { mapa.invalidateSize(); }, 50);
    });
  });
})();
