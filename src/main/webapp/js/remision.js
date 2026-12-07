/*
 * Remisión del pedido por WhatsApp.
 * - Botón principal: descarga el PDF y abre el chat de la bodega con el
 *   pedido y el enlace de la remisión (funciona en celular y computador).
 * - En celulares que lo permiten aparece "Adjuntar el PDF": abre el menú
 *   Compartir con el PDF listo para elegir WhatsApp.
 * WhatsApp no deja que una página web envíe archivos sola: el cliente
 * siempre toca "Enviar" dentro de WhatsApp.
 */
(function () {
  function descargar(url, nombre) {
    var a = document.createElement('a');
    a.href = url; a.download = nombre || 'remision.pdf';
    a.style.display = 'none';
    document.body.appendChild(a); a.click(); a.remove();
  }

  document.querySelectorAll('[data-remision-wa]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      // El enlace abre WhatsApp en otra pestaña; además dejamos el PDF descargado.
      descargar(btn.dataset.pdf, btn.dataset.nombre);
    });
  });

  var compartir = document.querySelector('[data-remision-compartir]');
  if (!compartir || !navigator.canShare || !window.File) return;

  // Se prepara el archivo antes del toque: algunos celulares solo permiten
  // abrir "Compartir" justo en el momento del toque.
  var archivo = null;
  fetch(compartir.dataset.pdf, { credentials: 'same-origin' })
    .then(function (r) { return r.ok ? r.blob() : null; })
    .then(function (blob) {
      if (!blob) return;
      var f = new File([blob], compartir.dataset.nombre, { type: 'application/pdf' });
      if (navigator.canShare({ files: [f] })) {
        archivo = f;
        compartir.classList.remove('d-none');
      }
    })
    .catch(function () {});

  compartir.addEventListener('click', function () {
    if (!archivo) return;
    navigator.share({ files: [archivo], text: compartir.dataset.texto }).catch(function () {});
  });
})();
