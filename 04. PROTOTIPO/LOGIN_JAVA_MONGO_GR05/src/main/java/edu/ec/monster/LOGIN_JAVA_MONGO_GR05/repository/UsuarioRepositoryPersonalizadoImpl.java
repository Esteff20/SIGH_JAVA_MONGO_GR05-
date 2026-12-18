package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.limit;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.lookup;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationUpdate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

/** Spring Data une esta clase con UsuarioRepository por el sufijo "Impl". */
public class UsuarioRepositoryPersonalizadoImpl implements UsuarioRepositoryPersonalizado {

    private final MongoTemplate mongoTemplate;

    public UsuarioRepositoryPersonalizadoImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public Optional<Usuario> buscarCompletoPorCodigo(String codigoUsuario) {
        return buscar(Criteria.where("_id").is(codigoUsuario));
    }

    @Override
    public Optional<Usuario> buscarActivoPorPersona(String codigoPersona) {
        return buscar(Criteria.where("personaCodigo").is(codigoPersona).and("estado").is("A"));
    }

    /** Equivalente al SELECT ... INNER JOIN de SQL: $match + dos $lookup. */
    private Optional<Usuario> buscar(Criteria filtro) {
        Aggregation consulta = newAggregation(
                match(filtro),
                lookup("personas", "personaCodigo", "_id", "persona"),
                lookup("estados", "estado", "_id", "estadoInfo"),
                limit(1));

        Usuario usuario = mongoTemplate.aggregate(consulta, "usuarios", Usuario.class).getUniqueMappedResult();
        return Optional.ofNullable(usuario).filter(u -> u.getPersona() != null);
    }

    /**
     * Suma un intento fallido y bloquea la cuenta al llegar al maximo en UNA operacion
     * atomica (update con pipeline), sin leer y escribir por separado.
     */
    @Override
    public void registrarIntentoFallido(String codigoUsuario, int maximoIntentos) {
        AggregationOperation sumarIntento = contexto -> new Document("$set", new Document()
                .append("intentosFallidos", new Document("$add", List.of("$intentosFallidos", 1)))
                .append("fechaModificacion", "$$NOW"));

        AggregationOperation bloquear = contexto -> new Document("$set", new Document("estado",
                new Document("$cond", List.of(
                        new Document("$gte", List.of("$intentosFallidos", maximoIntentos)),
                        "B",
                        "$estado"))));

        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(codigoUsuario).and("estado").is("A")),
                AggregationUpdate.from(List.of(sumarIntento, bloquear)),
                Usuario.class);
    }

    @Override
    public void reiniciarIntentos(String codigoUsuario) {
        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(codigoUsuario)),
                new Update().set("intentosFallidos", 0).set("fechaModificacion", LocalDateTime.now()),
                Usuario.class);
    }

    /** Reactiva la cuenta cuando ya paso el tiempo de bloqueo temporal. */
    @Override
    public void desbloquearSiVencio(String codigoUsuario, int minutosBloqueo) {
        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(codigoUsuario)
                        .and("estado").is("B")
                        .and("fechaModificacion").lte(LocalDateTime.now().minusMinutes(minutosBloqueo))),
                new Update().set("estado", "A").set("intentosFallidos", 0).set("fechaModificacion", LocalDateTime.now()),
                Usuario.class);
    }

    @Override
    public void cambiarPassword(String codigoUsuario, String passwordHash) {
        mongoTemplate.updateFirst(
                Query.query(Criteria.where("_id").is(codigoUsuario)),
                new Update().set("passwordHash", passwordHash)
                        .set("intentosFallidos", 0)
                        .set("fechaModificacion", LocalDateTime.now()),
                Usuario.class);
    }
}
