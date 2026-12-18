package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Coleccion personas (antes tabla PEPER_PERSON). */
@Document(collection = "personas")
public class Persona {

    @Id
    private String codigoPersona;   // _id, ejemplo P00004

    private String cedula;
    private String nombres;
    private String apellidos;
    private String email;

    public Persona() {
    }

    public String getCodigoPersona() {
        return codigoPersona;
    }

    public void setCodigoPersona(String codigoPersona) {
        this.codigoPersona = codigoPersona;
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCorreo() {
        return email;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }
}
