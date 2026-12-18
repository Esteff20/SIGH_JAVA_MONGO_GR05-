package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

// Respuesta de una operacion del servicio: si salio bien, el mensaje para
// el usuario y los errores de cada campo del formulario.
public class ResultadoOperacion {

    private boolean exito;
    private String mensaje;
    private final Map<String, String> errores = new LinkedHashMap<>();

    public boolean isExito() {
        return exito;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Map<String, String> getErrores() {
        return errores;
    }

    public void agregarError(String campo, String mensaje) {
        exito = false;
        errores.put(campo, mensaje);
    }

    public static ResultadoOperacion correcto(String mensaje) {
        ResultadoOperacion r = new ResultadoOperacion();
        r.exito = true;
        r.mensaje = mensaje;
        return r;
    }

    public static ResultadoOperacion error(String mensaje) {
        ResultadoOperacion r = new ResultadoOperacion();
        r.mensaje = mensaje;
        return r;
    }

    public static ResultadoOperacion errorCampo(String campo, String mensaje) {
        ResultadoOperacion r = new ResultadoOperacion();
        r.agregarError(campo, mensaje);
        return r;
    }
}
