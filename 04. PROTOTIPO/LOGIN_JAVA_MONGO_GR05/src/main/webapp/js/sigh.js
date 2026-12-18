// Mensajes con SweetAlert2. Sin JavaScript, los avisos siguen visibles en la pagina.
document.addEventListener("DOMContentLoaded", function () {
    var color = "#0e7fa8";
    var mensaje = document.getElementById("mensaje");
    if (mensaje && window.Swal) {
        mensaje.hidden = true;
        Swal.fire({ icon: mensaje.dataset.tipo, title: mensaje.dataset.titulo, text: mensaje.textContent.trim(), confirmButtonColor: color });
    }

    // Formularios con data-confirmar (por ejemplo, Eliminar) piden confirmacion antes de enviarse.
    // Sin SweetAlert se usa el confirm() del navegador.
    document.querySelectorAll("form[data-confirmar]").forEach(function (form) {
        form.addEventListener("submit", function (e) {
            if (form.dataset.confirmado === "si") {
                return;
            }
            e.preventDefault();
            var pregunta = form.dataset.confirmar;

            if (!window.Swal) {
                if (window.confirm(pregunta)) {
                    form.dataset.confirmado = "si";
                    form.submit();
                }
                return;
            }

            Swal.fire({
                icon: "warning",
                title: "Confirmar",
                text: pregunta,
                showCancelButton: true,
                confirmButtonText: "Sí, eliminar",
                cancelButtonText: "Cancelar",
                confirmButtonColor: "#e05260",
                focusCancel: true
            }).then(function (r) {
                if (r.isConfirmed) {
                    form.dataset.confirmado = "si";
                    form.submit();
                }
            });
        });
    });

    var destino = document.getElementById("destino");
    if (destino && window.Swal) {
        Swal.fire({
            icon: "success",
            title: "Acceso permitido",
            text: "Bienvenido, " + destino.dataset.usuario + ".",
            confirmButtonText: "Continuar",
            confirmButtonColor: color,
            timer: 1800,
            timerProgressBar: true
        }).then(function () {
            window.location.href = destino.dataset.url;
        });
    }
});
