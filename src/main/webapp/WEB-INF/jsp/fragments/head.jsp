<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> | Bodegazo de la Teja</title>
    <meta name="description" content="Bodegazo de la Teja - Impermeabilizaciones y tejas UPVC de calidad. Cotiza en línea, calcula tu material y encuentra el producto ideal para tu proyecto.">

    <meta name="theme-color" content="#16110e">
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/images/favicon.png">

    <!-- Tipografías de marca: Bricolage Grotesque (títulos) + Manrope (texto).
         Si no cargan (sin internet), el sitio usa la fuente del sistema. -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Bricolage+Grotesque:opsz,wght@12..96,600;12..96,700;12..96,800&family=Manrope:wght@400;500;600;700;800&display=swap">

    <!-- Bootstrap 5 (WebJars) -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/webjars/bootstrap/5.3.3/css/bootstrap.min.css">
    <!-- Bootstrap Icons -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/webjars/bootstrap-icons/1.11.3/font/bootstrap-icons.css">

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <%-- Activa las animaciones de aparición solo si hay JavaScript (si no, todo se ve normal) --%>
    <script>document.documentElement.classList.add('js-anim');</script>
</head>
