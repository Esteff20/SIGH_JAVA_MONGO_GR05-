package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/** Coleccion estados (antes tabla XEEST_ESTAD). */
@Document(collection = "estados")
public class Estado {

    @Id
    private String codigo;          // A, I, B

    private String descripcion;     // ACTIVO, INACTIVO, BLOQUEADO

    public Estado() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
