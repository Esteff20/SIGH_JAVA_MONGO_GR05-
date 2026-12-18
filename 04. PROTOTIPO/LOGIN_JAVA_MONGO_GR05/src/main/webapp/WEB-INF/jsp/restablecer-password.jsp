<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>SIGH - Restablecer contraseña</title>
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
        <h1>Crea una contraseña nueva</h1>
        <p>Cuando la guardes, este enlace dejará de funcionar y podrás iniciar sesión con tu nueva contraseña.</p>
    </div>

    <section class="tarjeta formulario">
        <h2>Restablecer contraseña</h2>

        <c:if test="${not empty error}">
            <p id="mensaje" class="aviso aviso-error" role="alert" data-tipo="error" data-titulo="Atención"><c:out value="${error}" /></p>
        </c:if>
        <c:if test="${not empty mensaje}">
            <p id="mensaje" class="aviso aviso-ok" role="status" data-tipo="success" data-titulo="Listo"><c:out value="${mensaje}" /></p>
        </c:if>

        <c:choose>
            <c:when test="${tokenValido}">
                <p class="ayuda"><c:out value="${requisitos}" /></p>

                <form action="${pageContext.request.contextPath}/restablecer-password" method="post">
                    <input type="hidden" name="token" value="<c:out value='${token}' />" />

                    <label for="password" class="form-label">Nueva contraseña</label>
                    <div class="input-group mb-3">
                        <span class="input-group-text"><i class="bi bi-lock" aria-hidden="true"></i></span>
                        <input type="password" class="form-control" id="password" name="password" autocomplete="new-password" required autofocus />
                    </div>

                    <label for="confirmacion" class="form-label">Confirmar contraseña</label>
                    <div class="input-group mb-3">
                        <span class="input-group-text"><i class="bi bi-lock-fill" aria-hidden="true"></i></span>
                        <input type="password" class="form-control" id="confirmacion" name="confirmacion" autocomplete="new-password" required />
                    </div>

                    <button type="submit" class="btn btn-sigh">Guardar contraseña <i class="bi bi-check2" aria-hidden="true"></i></button>
                </form>
            </c:when>
            <c:when test="${empty mensaje}">
                <p class="aviso aviso-error">El enlace no es válido, ya se usó o venció. Solicita uno nuevo.</p>
                <a class="btn btn-sigh" href="${pageContext.request.contextPath}/recuperar-password">Solicitar otro enlace</a>
            </c:when>
        </c:choose>

        <a class="enlace enlace-centro" href="${pageContext.request.contextPath}/login"><i class="bi bi-arrow-left" aria-hidden="true"></i> Volver al inicio de sesión</a>
    </section>
</main>

<p class="pie">Subsistema de seguridad &middot; Spring Boot y MongoDB &middot; GR05</p>
    <script src="${pageContext.request.contextPath}/lib/bootstrap/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.all.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/sigh.js"></script>
</body>
</html>
