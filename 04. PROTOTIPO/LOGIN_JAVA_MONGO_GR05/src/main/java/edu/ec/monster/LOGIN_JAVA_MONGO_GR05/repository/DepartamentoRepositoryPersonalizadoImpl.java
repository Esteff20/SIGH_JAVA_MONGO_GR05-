package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Departamento;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

public class DepartamentoRepositoryPersonalizadoImpl implements DepartamentoRepositoryPersonalizado {

    private final MongoTemplate mongoTemplate;

    public DepartamentoRepositoryPersonalizadoImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /** Equivale a WHERE PEDEP_CODIGO LIKE '%texto%' OR PEDEP_DESCRI LIKE '%texto%' ORDER BY PEDEP_CODIGO. */
    @Override
    public List<Departamento> listar(String texto) {
        Query consulta = new Query().with(Sort.by("codigoDepar"));
        if (texto != null && !texto.isEmpty()) {
            String patron = escaparRegex(texto);
            consulta.addCriteria(new Criteria().orOperator(
                    Criteria.where("codigoDepar").regex(patron, "i"),
                    Criteria.where("descriDepar").regex(patron, "i")));
        }
        return mongoTemplate.find(consulta, Departamento.class);
    }

    @Override
    public boolean actualizarDescripcion(Departamento d) {
        return mongoTemplate.updateFirst(
                Query.query(Criteria.where("codigoDepar").is(d.getCodigoDepar())),
                new Update().set("descriDepar", d.getDescriDepar()),
                Departamento.class).getMatchedCount() > 0;
    }

    @Override
    public boolean eliminar(String codigo) {
        return mongoTemplate.remove(
                Query.query(Criteria.where("codigoDepar").is(codigo)),
                Departamento.class).getDeletedCount() > 0;
    }

    @Override
    public boolean tieneCargos(String codigo) {
        return mongoTemplate.exists(Query.query(Criteria.where("departamentoCodigo").is(codigo)), "cargos");
    }

    /** Los simbolos que escriba el usuario (. * ( ...) se buscan como texto normal. */
    static String escaparRegex(String texto) {
        return texto.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0");
    }
}
