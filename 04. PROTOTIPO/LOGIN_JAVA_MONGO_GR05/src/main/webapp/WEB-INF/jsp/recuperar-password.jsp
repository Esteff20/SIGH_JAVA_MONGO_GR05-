<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>SIGH - Recuperar contraseña</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/bootstrap/css/bootstrap.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/bootstrap-icons/bootstrap-icons.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css" />
</head>
<body>
<header class="encabezado">
    <div class="logo">
        <span class="logo-icono"><i class="bi bi-hospital" aria-hidden="true"></i></span>
        <div>
            <strong>SIGH</strong>
            <small>Hospital General Monster Salud</small>
        </div>
    </div>
</header>

<main class="portada">
    <div class="portada-texto">
        <span class="etiqueta">Recuperación de acceso</span>
        <h1>¿Olvidaste tu contraseña?</h1>
        <p>Te enviaremos un enlace de un solo uso, válido por 30 minutos, para que crees una contraseña nueva.</p>
    </div>

    <section class="tarjeta formulario">
        <h2>Recuperar contraseña</h2>
        <p class="ayuda">Escribe el correo asociado a tu cuenta.</p>

        <c:if test="${not empty error}">
            <p id="mensaje" class="aviso aviso-error" role="alert" data-tipo="error" data-titulo="Atención"><c:out value="${error}" /></p>
        </c:if>
        <c:if test="${not empty mensaje}">
            <p id="mensaje" class="aviso aviso-ok" role="status" data-tipo="success" data-titulo="Listo"><c:out value="${mensaje}" /></p>
        </c:if>

        <form action="${pageContext.request.contextPath}/recuperar-password" method="post">
            <label for="correo" class="form-label">Correo</label>
            <div class="input-group mb-3">
                <span class="input-group-text"><i class="bi bi-envelope-at" aria-hidden="true"></i></span>
                <input type="email" class="form-control" id="correo" name="correo" maxlength="100" autocomplete="email" placeholder="usuario@monstersalud.test" required autofocus />
            </div>

            <button type="submit" class="btn btn-sigh">Enviar enlace <i class="bi bi-send" aria-hidden="true"></i></button>
        </form>

        <a class="enlace enlace-centro" href="${pageContext.request.contextPath}/login"><i class="bi bi-arrow-left" aria-hidden="true"></i> Volver al inicio de sesión</a>
    </section>
</main>

<p class="pie">Subsistema de seguridad &middot; Spring Boot y MongoDB &middot; GR05</p>
    <script src="${pageContext.request.contextPath}/lib/bootstrap/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.all.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/sigh.js"></script>
</body>
</html>
