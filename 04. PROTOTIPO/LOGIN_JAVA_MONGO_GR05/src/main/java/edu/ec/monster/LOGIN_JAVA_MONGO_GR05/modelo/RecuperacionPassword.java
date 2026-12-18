package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Coleccion recuperaciones_password (antes tabla XEREC_RECPAS). */
@Document(collection = "recuperaciones_password")
public class RecuperacionPassword {

    @Id
    private String id;                      // ObjectId generado por MongoDB

    private String usuarioCodigo;
    private String tokenHash;               // SHA-256 del enlace; el enlace real solo viaja en el correo
    private LocalDateTime fechaExpiracion;
    private Boolean usado;
    private LocalDateTime fechaCreacion;

    public RecuperacionPassword() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsuarioCodigo() {
        return usuarioCodigo;
    }

    public void setUsuarioCodigo(String usuarioCodigo) {
        this.usuarioCodigo = usuarioCodigo;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public Boolean getUsado() {
        return usado;
    }

    public void setUsado(Boolean usado) {
        this.usado = usado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
