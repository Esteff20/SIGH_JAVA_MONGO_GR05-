package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Departamento;
import java.util.List;

public interface DepartamentoRepositoryPersonalizado {

    /** Todos, o los que contienen el texto en el codigo o la descripcion, ordenados por codigo. */
    List<Departamento> listar(String texto);

    /** Cambia la descripcion; false si el codigo ya no existe. */
    boolean actualizarDescripcion(Departamento departamento);

    /** Borra el departamento; false si el codigo ya no existe. */
    boolean eliminar(String codigo);

    /** MongoDB no tiene llaves foraneas: la aplicacion revisa si el departamento tiene cargos. */
    boolean tieneCargos(String codigo);
}
