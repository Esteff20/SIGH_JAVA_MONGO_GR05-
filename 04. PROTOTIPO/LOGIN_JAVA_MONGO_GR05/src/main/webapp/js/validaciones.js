// ===== VALIDACIONES DEL FORMULARIO DE DEPARTAMENTO (frmdepar) =====
// CodigoDepar : CHAR(3), obligatorio, solo letras o numeros
// DescriDepar : VARCHAR(50), obligatorio, solo letras y espacios
// El servidor repite estas reglas en DepartamentoServicio.
document.addEventListener("DOMContentLoaded", function () {
    var form = document.getElementById("formDepartamento");
    if (!form) {
        return;
    }

    var codigo = document.getElementById("codigoDepar");
    var descripcion = document.getElementById("descriDepar");
    var contador = document.getElementById("contador");

    function mostrar(input, idError, mensaje) {
        document.getElementById(idError).textContent = mensaje;
        input.classList.toggle("is-invalid", mensaje !== "");
    }

    function validarCodigo() {
        var valor = codigo.value.trim();
        var mensaje = "";
        if (valor === "") {
            mensaje = "El código es obligatorio.";
        } else if (!/^[A-Z0-9]{3}$/.test(valor)) {
            mensaje = "El código debe tener 3 letras o números, sin espacios ni símbolos.";
        }
        mostrar(codigo, "errorCodigo", mensaje);
        return mensaje === "";
    }

    function validarDescripcion() {
        var valor = descripcion.value.trim();
        var mensaje = "";
        if (valor === "") {
            mensaje = "La descripción es obligatoria.";
        } else if (valor.length < 3 || valor.length > 50) {
            mensaje = "La descripción debe tener entre 3 y 50 caracteres.";
        } else if (!/^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$/.test(valor)) {
            mensaje = "Use solo letras y espacios en la descripción.";
        }
        mostrar(descripcion, "errorDescripcion", mensaje);
        return mensaje === "";
    }

    codigo.addEventListener("input", function () {
        codigo.value = codigo.value.toUpperCase();
    });

    descripcion.addEventListener("input", function () {
        contador.textContent = descripcion.value.length + "/50";
    });

    form.addEventListener("submit", function (e) {
        // El codigo es de solo lectura al editar: no se valida
        var codigoOk = codigo.readOnly || validarCodigo();
        var descripcionOk = validarDescripcion();
        if (!codigoOk || !descripcionOk) {
            e.preventDefault();
        }
    });
});

// ===== VALIDACIONES DEL FORMULARIO DE CARGO (frmcargo) =====
// CodigoCargo : CHAR(3), obligatorio, solo letras o numeros
// CodigoDepar : obligatorio (se elige de la lista)
// DescriCargo : VARCHAR(50), obligatorio, solo letras y espacios
// El servidor repite estas reglas en CargoServicio.
document.addEventListener("DOMContentLoaded", function () {
    var form = document.getElementById("formCargo");
    if (!form) {
        return;
    }

    var codigo = document.getElementById("codigoCargo");
    var departamento = document.getElementById("codigoDepar");
    var descripcion = document.getElementById("descriCargo");
    var contador = document.getElementById("contador");

    function mostrar(input, idError, mensaje) {
        document.getElementById(idError).textContent = mensaje;
        input.classList.toggle("is-invalid", mensaje !== "");
    }

    function validarCodigo() {
        var valor = codigo.value.trim();
        var mensaje = "";
        if (valor === "") {
            mensaje = "El código es obligatorio.";
        } else if (!/^[A-Z0-9]{3}$/.test(valor)) {
            mensaje = "El código debe tener 3 letras o números, sin espacios ni símbolos.";
        }
        mostrar(codigo, "errorCodigo", mensaje);
        return mensaje === "";
    }

    function validarDepartamento() {
        var mensaje = departamento.value === "" ? "Seleccione el departamento al que pertenece el cargo." : "";
        mostrar(departamento, "errorDepartamento", mensaje);
        return mensaje === "";
    }

    function validarDescripcion() {
        var valor = descripcion.value.trim();
        var mensaje = "";
        if (valor === "") {
            mensaje = "La descripción es obligatoria.";
        } else if (valor.length < 3 || valor.length > 50) {
            mensaje = "La descripción debe tener entre 3 y 50 caracteres.";
        } else if (!/^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]+$/.test(valor)) {
            mensaje = "Use solo letras y espacios en la descripción.";
        }
        mostrar(descripcion, "errorDescripcion", mensaje);
        return mensaje === "";
    }

    codigo.addEventListener("input", function () {
        codigo.value = codigo.value.toUpperCase();
    });

    departamento.addEventListener("change", validarDepartamento);

    descripcion.addEventListener("input", function () {
        contador.textContent = descripcion.value.length + "/50";
    });

    form.addEventListener("submit", function (e) {
        // El codigo es de solo lectura al editar: no se valida
        var codigoOk = codigo.readOnly || validarCodigo();
        var departamentoOk = validarDepartamento();
        var descripcionOk = validarDescripcion();
        if (!codigoOk || !departamentoOk || !descripcionOk) {
            e.preventDefault();
        }
    });
});

// ===== FORMULARIO DE EMPLEADO (frmemp) =====
// 1. Combos dependientes: el combo de cargos muestra solo los cargos del departamento elegido
//    (data-depar) y el domicilio se elige provincia -> canton -> parroquia (data-padre).
// 2. Antes de enviar se revisan los campos: cedula ecuatoriana (modulo 10), registro
//    profesional, fechas y combos obligatorios.
// El servidor repite estas reglas en EmpleadoServicio.

// Cedula ecuatoriana: provincia 01-24 o 30, tercer digito menor a 6 y digito verificador modulo 10
function cedulaEcuatorianaValida(cedula) {
    if (!/^[0-9]{10}$/.test(cedula)) {
        return false;
    }
    var provincia = parseInt(cedula.substring(0, 2), 10);
    if ((provincia < 1 || provincia > 24) && provincia !== 30) {
        return false;
    }
    if (parseInt(cedula.charAt(2), 10) >= 6) {
        return false;
    }
    var suma = 0;
    for (var i = 0; i < 9; i++) {
        var digito = parseInt(cedula.charAt(i), 10) * (i % 2 === 0 ? 2 : 1);
        suma += digito > 9 ? digito - 9 : digito;
    }
    return (10 - suma % 10) % 10 === parseInt(cedula.charAt(9), 10);
}

// Deja en "hijo" solo las opciones cuyo atributo (data-depar o data-padre) coincide con el valor de "padre"
function crearFiltro(padre, hijo, atributo, textoSinPadre, textoNormal) {
    var todas = Array.prototype.slice.call(hijo.options, 1);
    return function () {
        var elegido = hijo.value;
        while (hijo.options.length > 1) {
            hijo.remove(1);
        }
        todas.forEach(function (opcion) {
            if (opcion.dataset[atributo] === padre.value) {
                hijo.appendChild(opcion);
            }
        });
        hijo.value = elegido;
        if (hijo.selectedIndex === -1) {
            hijo.selectedIndex = 0;
        }
        hijo.options[0].textContent = padre.value === "" ? textoSinPadre : textoNormal;
        hijo.disabled = padre.value === "";
    };
}

document.addEventListener("DOMContentLoaded", function () {
    var form = document.getElementById("formEmpleado");
    if (!form) {
        return;
    }

    var departamento = document.getElementById("codigoDepar");
    var cargo = document.getElementById("codigoCargo");
    var provincia = document.getElementById("codigoProvincia");
    var canton = document.getElementById("codigoCanton");
    var parroquia = document.getElementById("codigoParroquia");
    var codigo = document.getElementById("codigoPersona");
    var registro = document.getElementById("registroProfesional");
    var marcaRegistro = document.getElementById("marcaRegistro");
    var administrativos = registro.dataset.administrativos.split(",");

    var filtrarCargos = crearFiltro(departamento, cargo, "depar", "-- Primero elija un departamento --", "-- Seleccione un cargo --");
    var filtrarCantones = crearFiltro(provincia, canton, "padre", "-- Primero elija la provincia --", "-- Seleccione el cantón --");
    var filtrarParroquias = crearFiltro(canton, parroquia, "padre", "-- Primero elija el cantón --", "-- Seleccione la parroquia --");

    // El registro profesional es obligatorio fuera de los departamentos administrativos
    function registroObligatorio() {
        return departamento.value !== "" && administrativos.indexOf(departamento.value) === -1;
    }
    function marcarRegistro() {
        marcaRegistro.textContent = registroObligatorio() ? "*" : "";
    }

    filtrarCargos();
    filtrarCantones();
    filtrarParroquias();
    marcarRegistro();
    departamento.addEventListener("change", function () {
        filtrarCargos();
        marcarRegistro();
    });
    provincia.addEventListener("change", function () {
        filtrarCantones();
        filtrarParroquias();
    });
    canton.addEventListener("change", filtrarParroquias);

    codigo.addEventListener("input", function () {
        codigo.value = codigo.value.toUpperCase();
    });
    registro.addEventListener("input", function () {
        registro.value = registro.value.toUpperCase();
    });

    // Los combos deshabilitados no se envian: se habilitan justo antes de enviar
    form.addEventListener("submit", function () {
        cargo.disabled = false;
        canton.disabled = false;
        parroquia.disabled = false;
    }, true);

    function valor(id) {
        return document.getElementById(id).value.trim();
    }

    // Muestra el mensaje debajo del campo; devuelve true si no hay error
    function mostrar(id, mensaje) {
        document.getElementById("error-" + id).textContent = mensaje;
        document.getElementById(id).classList.toggle("is-invalid", mensaje !== "");
        return mensaje === "";
    }

    // Al corregir un campo se borra su mensaje de error
    function limpiarError(evento) {
        var mensaje = document.getElementById("error-" + evento.target.id);
        if (mensaje) {
            mensaje.textContent = "";
            evento.target.classList.remove("is-invalid");
        }
    }
    form.addEventListener("input", limpiarError);
    form.addEventListener("change", limpiarError);

    // Fecha de hoy en aaaa-mm-dd (las fechas en ese formato se comparan como texto)
    function hoy() {
        var d = new Date();
        return d.getFullYear() + "-" + ("0" + (d.getMonth() + 1)).slice(-2) + "-" + ("0" + d.getDate()).slice(-2);
    }
    function sumarAnios(fecha, anios) {
        return (parseInt(fecha.substring(0, 4), 10) + anios) + fecha.substring(4);
    }

    function mensajeCedula() {
        var c = valor("cedula");
        if (!/^[0-9]{10}$/.test(c)) {
            return "La cédula debe tener 10 números.";
        }
        return cedulaEcuatorianaValida(c) ? "" : "La cédula no es válida: revise el código de provincia y el dígito verificador.";
    }

    function mensajeRegistro() {
        var r = valor("registroProfesional");
        if (r === "") {
            return registroObligatorio() ? "El registro profesional es obligatorio para el personal de áreas asistenciales." : "";
        }
        var partes = /^MSP-[0-9]{4}-([0-9]{4})$/.exec(r);
        if (!partes) {
            return "El registro debe tener el formato MSP-0000-AAAA (ej: MSP-1029-2018).";
        }
        var anio = parseInt(partes[1], 10);
        if (anio > new Date().getFullYear()) {
            return "El año del registro profesional no puede ser futuro.";
        }
        var nacimiento = valor("fechaNacimiento");
        if (nacimiento !== "" && anio < parseInt(nacimiento.substring(0, 4), 10) + 18) {
            return "El año del registro no puede ser anterior a la mayoría de edad del empleado.";
        }
        return "";
    }

    // Validacion inmediata de la cedula al salir del campo
    document.getElementById("cedula").addEventListener("blur", function () {
        if (valor("cedula") !== "") {
            mostrar("cedula", mensajeCedula());
        }
    });
    registro.addEventListener("blur", function () {
        mostrar("registroProfesional", mensajeRegistro());
    });

    form.addEventListener("submit", function (e) {
        var letras = /^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]{2,50}$/;
        var ok = true;
        var nacimiento = valor("fechaNacimiento");
        var ingreso = valor("fechaIngreso");
        var salida = valor("fechaSalida");

        // El codigo es de solo lectura al editar: no se valida
        if (!codigo.readOnly) {
            ok = mostrar("codigoPersona", /^[A-Z0-9]{6}$/.test(valor("codigoPersona")) ? "" : "El código debe tener 6 letras o números (ej: P00007).") && ok;
        }
        ok = mostrar("cedula", mensajeCedula()) && ok;
        ok = mostrar("apellidos", letras.test(valor("apellidos")) ? "" : "Ingrese los apellidos (solo letras, 2 a 50).") && ok;
        ok = mostrar("nombres", letras.test(valor("nombres")) ? "" : "Ingrese los nombres (solo letras, 2 a 50).") && ok;

        var msgNacimiento = "";
        if (nacimiento === "") {
            msgNacimiento = "Ingrese la fecha de nacimiento.";
        } else if (sumarAnios(nacimiento, 18) > hoy()) {
            msgNacimiento = "El empleado debe ser mayor de edad.";
        }
        ok = mostrar("fechaNacimiento", msgNacimiento) && ok;

        ok = mostrar("codigoSexo", valor("codigoSexo") !== "" ? "" : "Seleccione el sexo.") && ok;
        ok = mostrar("codigoProvincia", valor("codigoProvincia") !== "" ? "" : "Seleccione la provincia de domicilio.") && ok;
        ok = mostrar("codigoCanton", valor("codigoCanton") !== "" ? "" : "Seleccione el cantón de domicilio.") && ok;
        ok = mostrar("codigoParroquia", valor("codigoParroquia") !== "" ? "" : "Seleccione la parroquia de domicilio.") && ok;
        ok = mostrar("direccion", valor("direccion") !== "" ? "" : "La dirección es obligatoria.") && ok;
        ok = mostrar("telefono", /^[0-9]{7,10}$/.test(valor("telefono")) ? "" : "El teléfono debe tener entre 7 y 10 números.") && ok;
        ok = mostrar("email", /^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(valor("email")) ? "" : "Ingrese un correo válido.") && ok;
        ok = mostrar("codigoDepar", valor("codigoDepar") !== "" ? "" : "Seleccione el departamento.") && ok;
        ok = mostrar("codigoCargo", valor("codigoCargo") !== "" ? "" : "Seleccione el cargo.") && ok;
        ok = mostrar("registroProfesional", mensajeRegistro()) && ok;

        var msgIngreso = "";
        if (ingreso === "") {
            msgIngreso = "Ingrese la fecha de ingreso.";
        } else if (ingreso > hoy()) {
            msgIngreso = "La fecha de ingreso no puede ser futura.";
        } else if (nacimiento !== "" && ingreso < sumarAnios(nacimiento, 18)) {
            msgIngreso = "A la fecha de ingreso el empleado debía ser mayor de edad.";
        }
        ok = mostrar("fechaIngreso", msgIngreso) && ok;

        var msgSalida = "";
        if (salida !== "" && ingreso !== "" && salida < ingreso) {
            msgSalida = "La fecha de salida no puede ser anterior a la de ingreso.";
        } else if (salida !== "" && salida > hoy()) {
            msgSalida = "La fecha de salida no puede ser futura.";
        }
        ok = mostrar("fechaSalida", msgSalida) && ok;

        if (!ok) {
            e.preventDefault();
            // Si no se envia, los combos dependientes vuelven a su estado
            filtrarCargos();
            filtrarCantones();
            filtrarParroquias();
        }
    });
});

// ===== FORMULARIO DE OPCIONES POR PERFIL (frmperfil) =====
// 1. Al cambiar el perfil se cargan sus opciones.
// 2. La casilla "Todas" de cada subsistema marca o desmarca sus opciones
//    (queda a medias cuando solo algunas estan marcadas).
// 3. Si el perfil tiene usuarios activos, no se permite guardar sin ninguna opcion.
// El servidor repite estas reglas en PerfilServicio.
document.addEventListener("DOMContentLoaded", function () {
    var elegir = document.getElementById("formElegirPerfil");
    if (elegir) {
        document.getElementById("codigoPerfil").addEventListener("change", function () {
            elegir.submit();
        });
    }

    var form = document.getElementById("formOpciones");
    if (!form) {
        return;
    }

    var contador = document.getElementById("contadorOpciones");
    var usuariosActivos = parseInt(document.getElementById("usuariosActivos").value, 10);

    function actualizarContador() {
        var marcadas = form.querySelectorAll(".casilla-opcion:checked").length;
        var total = form.querySelectorAll(".casilla-opcion").length;
        contador.textContent = marcadas + " de " + total + " opciones marcadas.";
    }

    form.querySelectorAll(".grupo-opciones").forEach(function (grupo) {
        var todas = grupo.querySelector(".casilla-todas");
        var casillas = grupo.querySelectorAll(".casilla-opcion");
        // Insignia "marcadas/total" de la pestaña del subsistema (solo en la version con pestañas)
        var insignia = document.getElementById("badge-" + grupo.dataset.sistema);

        function revisarTodas() {
            var marcadas = grupo.querySelectorAll(".casilla-opcion:checked").length;
            todas.checked = marcadas === casillas.length;
            todas.indeterminate = marcadas > 0 && marcadas < casillas.length;
            if (insignia) {
                insignia.textContent = marcadas + "/" + casillas.length;
            }
        }

        todas.addEventListener("change", function () {
            casillas.forEach(function (c) {
                c.checked = todas.checked;
            });
            revisarTodas();
            actualizarContador();
        });
        casillas.forEach(function (c) {
            c.addEventListener("change", function () {
                revisarTodas();
                actualizarContador();
                document.getElementById("error-opciones").textContent = "";
            });
        });
        revisarTodas();
    });
    actualizarContador();

    form.addEventListener("submit", function (e) {
        if (usuariosActivos > 0 && form.querySelectorAll(".casilla-opcion:checked").length === 0) {
            e.preventDefault();
            document.getElementById("error-opciones").textContent =
                "El perfil tiene usuarios activos: marque al menos una opción.";
        }
    });
});

// ===== REPORTES (frmreportes) =====
// El boton "Vista previa" carga el PDF en el visor de la pestaña (iframe).
// Mientras JasperReports genera el archivo se muestra un aviso; al terminar aparece el PDF.
document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".reporte-iframe").forEach(function (visor) {
        var aviso = document.getElementById(visor.dataset.vacio);
        var form = document.querySelector('form.reporte-form button[formtarget="' + visor.name + '"]');
        form = form ? form.form : null;

        if (form) {
            form.addEventListener("submit", function (e) {
                if (e.submitter && e.submitter.value === "vista") {
                    // Se arma la direccion a mano para abrir el visor de PDF ajustado al ancho y sin miniaturas
                    e.preventDefault();
                    var datos = new URLSearchParams(new FormData(form));
                    datos.set("accion", "vista");
                    visor.src = form.action + "?" + datos.toString() + "#navpanes=0&view=FitH";
                    aviso.innerHTML = '<span class="spinner-border text-info" role="status" aria-hidden="true"></span>'
                        + "<strong>Generando el reporte...</strong><span>JasperReports está armando el PDF.</span>";
                    aviso.hidden = false;
                    visor.classList.remove("con-reporte");
                }
            });
        }

        visor.addEventListener("load", function () {
            // El primer load (iframe vacio) no cuenta
            var cargado;
            try {
                cargado = visor.contentWindow.location.href !== "about:blank";
            } catch (ex) {
                cargado = true;
            }
            if (cargado) {
                aviso.hidden = true;
                visor.classList.add("con-reporte");
            }
        });
    });
});
