<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>SIGH - Acceso permitido</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/bootstrap/css/bootstrap.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/bootstrap-icons/bootstrap-icons.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css" />
</head>
<body>
<main class="centro">
    <section class="tarjeta text-center">
        <span class="logo-icono logo-grande"><i class="bi bi-hospital" aria-hidden="true"></i></span>
        <h1 class="mt-3">Acceso permitido</h1>
        <p id="destino" data-url="${pageContext.request.contextPath}/inicio" data-usuario="<c:out value='${codigoUsuario}' />">Preparando el panel para <c:out value="${codigoUsuario}" />...</p>
        <a class="btn btn-sigh" href="${pageContext.request.contextPath}/inicio">Continuar</a>
    </section>
</main>
    <script src="${pageContext.request.contextPath}/lib/bootstrap/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.all.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/sigh.js"></script>
</body>
</html>
