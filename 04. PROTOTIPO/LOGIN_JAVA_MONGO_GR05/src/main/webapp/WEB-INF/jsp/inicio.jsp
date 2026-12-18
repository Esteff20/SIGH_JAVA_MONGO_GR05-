<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>SIGH - Panel principal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/bootstrap/css/bootstrap.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/bootstrap-icons/bootstrap-icons.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/styles.css" />
</head>
<body>
<c:set var="menuActivo" value="inicio" />
<%@ include file="/WEB-INF/jsp/comun/encabezado.jspf" %>

<main class="contenido">
    <span class="etiqueta">Panel principal</span>
    <h1>Bienvenido, <c:out value="${usuario.persona.nombreCompleto}" /></h1>
    <p class="aviso aviso-ok"><i class="bi bi-check-circle-fill" aria-hidden="true"></i> Acceso permitido.</p>

    <section class="tarjeta">
        <h2><i class="bi bi-person-vcard" aria-hidden="true"></i> Datos de la cuenta</h2>
        <dl class="datos">
            <dt>Usuario</dt>
            <dd><c:out value="${usuario.codigoUsuario}" /></dd>
            <dt>Estado</dt>
            <dd><c:out value="${usuario.estadoDescripcion}" /></dd>
            <dt>Código de persona</dt>
            <dd><c:out value="${usuario.persona.codigoPersona}" /></dd>
            <dt>Correo</dt>
            <dd><c:out value="${usuario.persona.correo}" /></dd>
            <dt>Fecha de creación</dt>
            <dd><c:out value="${fechaCreacion}" /></dd>
        </dl>
    </section>

    <section class="tarjeta mt-4">
        <h2><i class="bi bi-grid" aria-hidden="true"></i> Módulos disponibles</h2>
        <a class="btn btn-sigh btn-auto" href="${pageContext.request.contextPath}/departamentos">
            <i class="bi bi-building" aria-hidden="true"></i> Departamentos
        </a>
    </section>
</main>
    <script src="${pageContext.request.contextPath}/lib/bootstrap/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/lib/sweetalert2/sweetalert2.all.min.js"></script>
    <script src="${pageContext.request.contextPath}/js/sigh.js"></script>
</body>
</html>
