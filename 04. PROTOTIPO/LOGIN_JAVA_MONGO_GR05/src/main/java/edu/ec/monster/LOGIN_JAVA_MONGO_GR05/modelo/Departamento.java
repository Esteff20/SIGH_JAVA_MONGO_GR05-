package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

/** Coleccion departamentos (antes tabla PEDEP_DEPAR). La usan el controlador y frmdepar.jsp. */
@Document(collection = "departamentos")
public class Departamento {

    @Id
    private String codigoDepar;         // _id: 3 letras o numeros (PEDEP_CODIGO)

    @Field("descripcion")
    private String descriDepar;         // descripcion: 3 a 50 caracteres (PEDEP_DESCRI)

    public Departamento() {
        this("", "");
    }

    public Departamento(String codigoDepar, String descriDepar) {
        this.codigoDepar = codigoDepar;
        this.descriDepar = descriDepar;
    }

    public String getCodigoDepar() {
        return codigoDepar;
    }

    public void setCodigoDepar(String codigoDepar) {
        this.codigoDepar = codigoDepar;
    }

    public String getDescriDepar() {
        return descriDepar;
    }

    public void setDescriDepar(String descriDepar) {
        this.descriDepar = descriDepar;
    }
}
