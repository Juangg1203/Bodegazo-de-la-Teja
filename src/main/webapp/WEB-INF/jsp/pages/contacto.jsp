<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/fragments/head.jsp"/>
<body>
<jsp:include page="/WEB-INF/jsp/fragments/navbar.jsp"/>

<main>
  <section class="hero-section">
    <div class="container text-center">
      <span class="eyebrow eyebrow-center mb-3">Contacto</span>
      <h1 class="mb-2">Contáctanos</h1>
      <p class="lead mb-0">Escríbenos y te ayudamos a encontrar el material ideal para tu proyecto.</p>
    </div>
  </section>

  <section class="section">
    <div class="container">
      <div class="row g-5">
        <div class="col-lg-5">
          <span class="eyebrow">Hablemos</span>
          <h2 class="fw-bold mt-2 mb-4">Información de contacto</h2>
          <div class="contacto-item">
            <span class="icono-teja"><i class="bi bi-whatsapp"></i></span>
            <div>
              <div class="rotulo">WhatsApp</div>
              <div class="valor"><a href="https://wa.me/57${empresaWhatsapp}" target="_blank" rel="noopener"><c:out value="${empresaWhatsapp}"/></a></div>
            </div>
          </div>
          <div class="contacto-item">
            <span class="icono-teja"><i class="bi bi-telephone-fill"></i></span>
            <div>
              <div class="rotulo">Teléfono</div>
              <div class="valor"><a href="tel:+57${empresaTelefono}"><c:out value="${empresaTelefono}"/></a></div>
            </div>
          </div>
          <div class="contacto-item">
            <span class="icono-teja"><i class="bi bi-envelope-fill"></i></span>
            <div>
              <div class="rotulo">Correo</div>
              <div class="valor"><a href="mailto:${empresaCorreo}"><c:out value="${empresaCorreo}"/></a></div>
            </div>
          </div>
          <div class="contacto-item">
            <span class="icono-teja"><i class="bi bi-geo-alt-fill"></i></span>
            <div>
              <div class="rotulo">Ubicación</div>
              <div class="valor"><c:out value="${empresaDireccion}"/></div>
            </div>
          </div>
          <div class="ratio ratio-4x3 mapa-marco mt-4">
            <iframe
                src="https://www.google.com/maps?q=${empresaDireccionUrl}&output=embed"
                style="border:0;" allowfullscreen="" loading="lazy"
                referrerpolicy="no-referrer-when-downgrade">
            </iframe>
          </div>
        </div>

        <div class="col-lg-7">
          <div class="card card-bodegazo p-4 p-md-5">
            <span class="eyebrow">Escríbenos</span>
            <h3 class="fw-bold mt-2 mb-1">Envíanos tu mensaje</h3>
            <p class="text-muted mb-4">Cuéntanos qué necesitas y te ayudamos a encontrar el material ideal para tu proyecto.</p>

            <c:if test="${enviado}">
              <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i>
                ¡Gracias, <c:out value="${nombreEnviado}"/>! Recibimos tu mensaje y te contactaremos pronto.
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
              </div>
            </c:if>

            <form action="${pageContext.request.contextPath}/contacto" method="post" id="formContacto">
              <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

              <div class="mb-3">
                <label for="nombre" class="form-label">Nombre completo</label>
                <input type="text" class="form-control" id="nombre" name="nombre" required maxlength="150" placeholder="Tu nombre y apellido" autocomplete="name">
              </div>
              <div class="mb-3">
                <label for="correo" class="form-label">Correo electrónico</label>
                <input type="email" class="form-control" id="correo" name="correo" required maxlength="150" placeholder="tucorreo@ejemplo.com" autocomplete="email">
              </div>
              <div class="mb-3">
                <label for="mensaje" class="form-label">Mensaje</label>
                <textarea class="form-control" id="mensaje" name="mensaje" rows="5" required maxlength="1000" placeholder="Ej.: necesito cotizar tejas para un techo de 6 x 4 m"></textarea>
              </div>
              <button type="submit" class="btn btn-whatsapp btn-lg w-100">
                <i class="bi bi-whatsapp me-1"></i> Enviar por WhatsApp
              </button>
              <p class="text-muted small mt-3 mb-0 text-center"><i class="bi bi-info-circle me-1"></i>Se abrirá WhatsApp con tu mensaje ya escrito — solo confirma el envío ahí.</p>
            </form>
          </div>
        </div>

        <script>
          document.getElementById('formContacto').addEventListener('submit', function () {
            var nombre = document.getElementById('nombre').value;
            var correo = document.getElementById('correo').value;
            var mensaje = document.getElementById('mensaje').value;
            var texto = 'Hola, mi nombre es ' + nombre + ' (' + correo + ').\n\n' + mensaje;
            var url = 'https://wa.me/57${empresaWhatsapp}?text=' + encodeURIComponent(texto);
            window.open(url, '_blank');
            // El formulario sigue su envío normal para mostrar el mensaje de "gracias" en esta página.
          });
        </script>
      </div>
    </div>
  </section>
</main>

<jsp:include page="/WEB-INF/jsp/fragments/footer.jsp"/>
<jsp:include page="/WEB-INF/jsp/fragments/scripts.jsp"/>
