package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.mapping.Document;

/** Coleccion usuarios (antes tabla XEUSU_USUAR). */
@Document(collection = "usuarios")
public class Usuario {

    @Id
    private String codigoUsuario;           // _id = codigo con el que se inicia sesion

    private String estado;                  // A, I, B (referencia a estados._id)
    private String personaCodigo;           // referencia a personas._id
    private String passwordHash;            // PBKDF2$iteraciones$salt$hash
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaModificacion;
    private Integer intentosFallidos;

    // Llegan con el $lookup de la consulta; nunca se escriben en la coleccion
    @ReadOnlyProperty
    private List<Persona> persona = new ArrayList<>();

    @ReadOnlyProperty
    private List<Estado> estadoInfo = new ArrayList<>();

    public Usuario() {
    }

    public String getCodigoUsuario() {
        return codigoUsuario;
    }

    public void setCodigoUsuario(String codigoUsuario) {
        this.codigoUsuario = codigoUsuario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPersonaCodigo() {
        return personaCodigo;
    }

    public void setPersonaCodigo(String personaCodigo) {
        this.personaCodigo = personaCodigo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public int getIntentosFallidos() {
        return intentosFallidos == null ? 0 : intentosFallidos;
    }

    public void setIntentosFallidos(Integer intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public void setPersona(List<Persona> persona) {
        this.persona = persona;
    }

    public void setEstadoInfo(List<Estado> estadoInfo) {
        this.estadoInfo = estadoInfo;
    }

    /** Persona unida con $lookup (la usa inicio.jsp como usuario.persona). */
    public Persona getPersona() {
        return persona == null || persona.isEmpty() ? null : persona.get(0);
    }

    public String getEstadoDescripcion() {
        return estadoInfo == null || estadoInfo.isEmpty() ? estado : estadoInfo.get(0).getDescripcion();
    }

    public boolean isActivo() {
        return "A".equals(estado);
    }
}
