<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>SIGH - Iniciar sesión</title>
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
        <span class="etiqueta">Subsistema de seguridad</span>
        <h1>Acceso al sistema hospitalario</h1>
        <p>Ingresa con tu cuenta del SIGH para continuar con tu trabajo en el Hospital General Monster Salud.</p>
    </div>

    <section class="tarjeta formulario">
        <h2>Iniciar sesión</h2>
        <p class="ayuda">Escribe tu usuario y contraseña para continuar.</p>

        <c:if test="${not empty error}">
            <p id="mensaje" class="aviso aviso-error" role="alert" data-tipo="error" data-titulo="Atención"><c:out value="${error}" /></p>
        </c:if>
        <c:if test="${not empty mensaje}">
            <p id="mensaje" class="aviso aviso-ok" role="status" data-tipo="success" data-titulo="Listo"><c:out value="${mensaje}" /></p>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="post" autocomplete="off">
            <label for="codigoUsuario" class="form-label">Usuario</label>
            <div class="input-group mb-3">
                <span class="input-group-text"><i class="bi bi-person-badge" aria-hidden="true"></i></span>
                <input type="text" class="form-control" id="codigoUsuario" name="codigoUsuario" value="<c:out value='${codigoUsuario}' />" maxlength="20" autocomplete="username" placeholder="Ejemplo: epincha" required autofocus />
            </div>

            <label for="password" class="form-label">Contraseña</label>
            <div class="input-group mb-2">
                <span class="input-group-text"><i class="bi bi-lock" aria-hidden="true"></i></span>
                <input type="password" class="form-control" id="password" name="password" autocomplete="current-password" placeholder="Ingresa tu contraseña" required />
            </div>

            <a class="enlace" href="${pageContext.request.contextPath}/recuperar-password">¿Olvidaste tu contraseña?</a>

            <button type="submit" class="btn btn-sigh">Ingresar <i class="bi bi-arrow-right" aria-hidden="true"></i></button>
        </form>
    </section>
</main>

<p class="pie">Subsistema de seguridad &middot; Spring Boot y MongoDB &middot; GR05</p>
    <script src="${pageContext.request.contextPath}/lib/bootstrap/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.all.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/sigh.js"></script>
</body>
</html>
