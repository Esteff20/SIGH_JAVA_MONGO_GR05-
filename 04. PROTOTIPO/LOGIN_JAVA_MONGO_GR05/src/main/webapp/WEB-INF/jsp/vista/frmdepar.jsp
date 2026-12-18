<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- frmdepar: mantenimiento de departamentos (coleccion departamentos de MongoDB). Controlador: DepartamentoControlador --%>
<c:set var="menuActivo" value="departamentos" />
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="errorCodigo" value="${errores['codigoDepar']}" />
<c:set var="errorDescripcion" value="${errores['descriDepar']}" />
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>SIGH - Departamentos</title>
    <link rel="stylesheet" href="${ctx}/lib/bootstrap/css/bootstrap.min.css" />
    <link rel="stylesheet" href="${ctx}/lib/bootstrap-icons/bootstrap-icons.min.css" />
    <link rel="stylesheet" href="${ctx}/lib/sweetalert2/sweetalert2.min.css" />
    <link rel="stylesheet" href="${ctx}/css/styles.css" />
</head>
<body>
<%@ include file="/WEB-INF/jsp/comun/encabezado.jspf" %>

<main class="contenido">
    <h1 class="visually-hidden">Departamentos</h1>

    <%@ include file="/WEB-INF/jsp/comun/mensajes.jspf" %>

    <!-- ===== MARCO DE PÁGINA (TabControl) =====
         Pestaña "Nuevo/Editar departamento" con el formulario y pestaña "Departamentos" con el buscador y el listado.
         El controlador decide en el atributo "pestana" cuál se abre; tabpage.js lleva al usuario a la pestaña con errores. -->
    <div class="marco-pagina" data-tabpage data-pestana-fija="${pestanaFija ? 'si' : 'no'}">
        <ul class="nav nav-tabs nav-sigh" role="tablist">
            <li class="nav-item" role="presentation">
                <button type="button" class="nav-link ${pestana == 'formulario' ? 'active' : ''}" id="tab-formulario" data-bs-toggle="tab" data-bs-target="#pane-formulario" data-pestana="formulario"
                        role="tab" aria-controls="pane-formulario" aria-selected="${pestana == 'formulario' ? 'true' : 'false'}">
                    <i class="bi bi-pencil-square" aria-hidden="true"></i> ${editando ? 'Editar departamento' : 'Nuevo departamento'}
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button type="button" class="nav-link ${pestana == 'listado' ? 'active' : ''}" id="tab-listado" data-bs-toggle="tab" data-bs-target="#pane-listado" data-pestana="listado"
                        role="tab" aria-controls="pane-listado" aria-selected="${pestana == 'listado' ? 'true' : 'false'}">
                    <i class="bi bi-list-ul" aria-hidden="true"></i> Departamentos <span class="badge-pestana">${fn:length(lista)}</span>
                </button>
            </li>
        </ul>
        <div class="tab-content">
            <!-- ===== TABPAGE 1: FORMULARIO ===== -->
            <div class="tab-pane fade ${pestana == 'formulario' ? 'show active' : ''}" id="pane-formulario" role="tabpanel" aria-labelledby="tab-formulario" tabindex="0">
                <!-- ===== FORMULARIO (nuevo o editar) ===== -->
                <section class="tarjeta mantenimiento">
                    <h2>${editando ? 'Editar departamento' : 'Nuevo departamento'}<c:if test="${editando}"> <c:out value="${departamento.codigoDepar}" /></c:if></h2>

                    <form id="formDepartamento" action="${ctx}/departamentos/${editando ? 'actualizar' : 'guardar'}" method="post" novalidate>

                        <div class="row g-3">
                            <div class="col-md-3">
                                <label for="codigoDepar" class="form-label">Código *</label>
                                <input type="text" class="form-control ${not empty errorCodigo ? 'is-invalid' : ''}" id="codigoDepar" name="codigoDepar"
                                       value="<c:out value='${departamento.codigoDepar}' />" maxlength="3" placeholder="Ej: PED" autocomplete="off"
                                       ${editando ? 'readonly' : ''} />
                                <span class="error-campo" id="errorCodigo"><c:out value="${errorCodigo}" /></span>
                            </div>
                            <div class="col-md-9">
                                <label for="descriDepar" class="form-label">Descripción *</label>
                                <input type="text" class="form-control ${not empty errorDescripcion ? 'is-invalid' : ''}" id="descriDepar" name="descriDepar"
                                       value="<c:out value='${departamento.descriDepar}' />" maxlength="50" placeholder="Ej: Pediatría" autocomplete="off"
                                       ${editando ? 'autofocus' : ''} />
                                <div class="d-flex justify-content-between">
                                    <span class="error-campo" id="errorDescripcion"><c:out value="${errorDescripcion}" /></span>
                                    <span class="contador" id="contador">${fn:length(departamento.descriDepar)}/50</span>
                                </div>
                            </div>
                        </div>

                        <div class="botones-form">
                            <c:if test="${editando}">
                                <a class="btn btn-sigh-claro" href="${ctx}/departamentos">Cancelar</a>
                            </c:if>
                            <button type="submit" class="btn btn-sigh btn-auto mt-0">
                                <i class="bi bi-check-lg" aria-hidden="true"></i> ${editando ? 'Actualizar' : 'Guardar'}
                            </button>
                        </div>
                    </form>
                </section>
            </div>

            <!-- ===== TABPAGE 2: LISTADO ===== -->
            <div class="tab-pane fade ${pestana == 'listado' ? 'show active' : ''}" id="pane-listado" role="tabpanel" aria-labelledby="tab-listado" tabindex="0">
                <!-- ===== BUSCADOR: filtra por codigo o descripcion ===== -->
                <form class="buscador" action="${ctx}/departamentos" method="get" role="search">
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-search" aria-hidden="true"></i></span>
                        <input type="search" class="form-control" id="buscar" name="buscar" value="<c:out value='${buscar}' />" maxlength="50"
                               placeholder="Buscar por código o descripción (ej: PED o pedia)" aria-label="Buscar departamento" />
                        <button type="submit" class="btn btn-sigh btn-auto mt-0">Buscar</button>
                    </div>
                    <c:if test="${not empty buscar}">
                        <p class="resultado-busqueda">
                            ${fn:length(lista)} resultado(s) para "<strong><c:out value="${buscar}" /></strong>".
                            <a class="enlace" href="${ctx}/departamentos">Ver todos</a>
                        </p>
                    </c:if>
                </form>

                <!-- ===== LISTADO ===== -->
                <section class="tarjeta">
                    <div class="table-responsive">
                        <table class="table tabla-sigh align-middle mb-0">
                            <thead>
                                <tr>
                                    <th scope="col">Código</th>
                                    <th scope="col">Descripción</th>
                                    <th scope="col" class="text-end">Acciones</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:if test="${empty lista}">
                                    <tr>
                                        <td colspan="3" class="text-center vacio">
                                            ${empty buscar ? 'No hay departamentos registrados.' : 'Ningún departamento coincide con la búsqueda.'}
                                        </td>
                                    </tr>
                                </c:if>
                                <c:forEach var="d" items="${lista}">
                                    <tr class="${editando && d.codigoDepar == departamento.codigoDepar ? 'fila-editando' : ''}">
                                        <td><span class="codigo"><c:out value="${d.codigoDepar}" /></span></td>
                                        <td><c:out value="${d.descriDepar}" /></td>
                                        <td class="text-end">
                                            <div class="acciones">
                                                <c:url var="urlEditar" value="/departamentos/editar">
                                                    <c:param name="codigo" value="${d.codigoDepar}" />
                                                </c:url>
                                                <a class="btn btn-sm btn-sigh-claro" href="${urlEditar}">
                                                    <i class="bi bi-pencil" aria-hidden="true"></i> Editar
                                                </a>
                                                <form action="${ctx}/departamentos/eliminar" method="post"
                                                      data-confirmar="<c:out value='¿Desea eliminar el departamento ${d.codigoDepar} - ${d.descriDepar}?' />">
                                                    <input type="hidden" name="codigoDepar" value="<c:out value='${d.codigoDepar}' />" />
                                                    <button type="submit" class="btn btn-sm btn-eliminar">
                                                        <i class="bi bi-trash" aria-hidden="true"></i> Eliminar
                                                    </button>
                                                </form>
                                            </div>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </section>
            </div>
        </div>
    </div>

</main>

<p class="pie">Subsistema de Personal &middot; Spring Boot, JSP y MongoDB &middot; GR05</p>

<script src="${ctx}/lib/bootstrap/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/lib/sweetalert2/sweetalert2.all.min.js"></script>
<script src="${ctx}/js/sigh.js"></script>
<script src="${ctx}/js/validaciones.js"></script>
<%-- tabpage.js va al final: revisa el resultado de las validaciones para abrir la pestaña con errores --%>
<script src="${ctx}/js/tabpage.js"></script>
</body>
</html>
