// ===== MARCO DE PÁGINA (TabControl / TabPage) =====
// Equivalente web del TabControl de WinForms: cada vista de mantenimiento agrupa su contenido
// en pestañas de Bootstrap (nav-tabs + tab-pane). Este script agrega lo que Bootstrap no hace solo:
//   1. Si un campo tiene error (del servidor o de validaciones.js), abre su pestaña y le pone el foco.
//   2. Marca con un icono rojo cada pestaña que tiene campos con error.
//   3. Botones "Anterior / Siguiente" (data-ir-pestana) para recorrer las pestañas del formulario.
//   4. Recuerda la pestaña principal en la URL (#formulario o #listado) para que F5 no la cambie.
// Va despues de validaciones.js: cuando una validacion cancela el envio, este script ya ve el error.
document.addEventListener("DOMContentLoaded", function () {
    if (!window.bootstrap) {
        return; // Sin Bootstrap las pestañas quedan como las dejo el servidor
    }

    // Boton (pestaña) que abre un panel
    function botonDe(panel) {
        return document.querySelector('[data-bs-toggle="tab"][data-bs-target="#' + panel.id + '"]');
    }

    function mostrar(boton) {
        bootstrap.Tab.getOrCreateInstance(boton).show();
    }

    // Abre todas las pestañas que contienen al elemento, de la exterior a la interior
    function abrirPestanasDe(elemento) {
        var paneles = [];
        var panel = elemento.closest(".tab-pane");
        while (panel) {
            paneles.unshift(panel);
            panel = panel.parentElement.closest(".tab-pane");
        }
        paneles.forEach(function (p) {
            var boton = botonDe(p);
            if (boton) {
                mostrar(boton);
            }
        });
    }

    // Pone o quita el icono de error en cada pestaña segun sus campos
    function marcarErrores(marco) {
        marco.querySelectorAll('[data-bs-toggle="tab"]').forEach(function (boton) {
            var panel = document.querySelector(boton.dataset.bsTarget);
            var cantidad = panel ? panel.querySelectorAll(".is-invalid").length : 0;
            var icono = boton.querySelector(".indicador-error");
            boton.classList.toggle("con-error", cantidad > 0);
            if (cantidad > 0 && !icono) {
                icono = document.createElement("span");
                icono.className = "indicador-error";
                icono.innerHTML = '<i class="bi bi-exclamation-circle-fill" aria-hidden="true"></i>';
                boton.appendChild(icono);
            }
            if (icono) {
                if (cantidad > 0) {
                    icono.title = cantidad + " campo(s) por corregir";
                } else {
                    icono.remove();
                }
            }
        });
    }

    // Lleva al primer campo con error (abriendo sus pestañas). Devuelve true si habia alguno
    function irAlPrimerError(contenedor) {
        var campo = contenedor.querySelector(".is-invalid");
        if (!campo) {
            return false;
        }
        abrirPestanasDe(campo);
        setTimeout(function () {
            campo.focus();
        }, 0);
        return true;
    }

    document.querySelectorAll("[data-tabpage]").forEach(function (marco) {
        // Al cargar: primero los errores que devolvio el servidor
        marcarErrores(marco);
        var habiaErrores = irAlPrimerError(marco);

        // Sin errores y sin pestaña impuesta por el servidor (editar, guardado fallido): respeta la URL
        if (!habiaErrores && marco.dataset.pestanaFija !== "si" && location.hash) {
            var pedida = marco.querySelector('[data-pestana="' + location.hash.substring(1) + '"]');
            if (pedida) {
                mostrar(pedida);
            }
        }

        // Guarda en la URL la pestaña principal elegida (sin agregar pasos al historial)
        marco.querySelectorAll("[data-pestana]").forEach(function (boton) {
            boton.addEventListener("shown.bs.tab", function () {
                history.replaceState(null, "", "#" + boton.dataset.pestana);
            });
        });

        // Botones Anterior / Siguiente dentro del formulario
        marco.querySelectorAll("[data-ir-pestana]").forEach(function (boton) {
            boton.addEventListener("click", function () {
                var destino = document.getElementById(boton.dataset.irPestana);
                if (destino) {
                    mostrar(destino);
                }
            });
        });

        marco.querySelectorAll("form").forEach(function (form) {
            // validaciones.js ya corrio: si cancelo el envio, mostrar donde esta el error
            form.addEventListener("submit", function (e) {
                if (e.defaultPrevented) {
                    marcarErrores(marco);
                    irAlPrimerError(form);
                }
            });
            // Al corregir un campo, el icono de su pestaña se actualiza
            form.addEventListener("input", function () {
                marcarErrores(marco);
            });
            form.addEventListener("change", function () {
                marcarErrores(marco);
            });
        });
    });
});
