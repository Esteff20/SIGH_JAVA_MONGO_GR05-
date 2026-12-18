package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.RecuperacionPassword;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

public class RecuperacionPasswordRepositoryPersonalizadoImpl implements RecuperacionPasswordRepositoryPersonalizado {

    private final MongoTemplate mongoTemplate;

    public RecuperacionPasswordRepositoryPersonalizadoImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    /**
     * findOneAndUpdate atomico: si dos solicitudes usan el mismo enlace a la vez,
     * solo una encuentra el documento con usado = false.
     */
    @Override
    public Optional<String> consumir(String tokenHash) {
        Query vigente = Query.query(Criteria.where("tokenHash").is(tokenHash)
                .and("usado").is(false)
                .and("fechaExpiracion").gt(LocalDateTime.now()));

        RecuperacionPassword enlace = mongoTemplate.findAndModify(vigente, new Update().set("usado", true), RecuperacionPassword.class);
        return Optional.ofNullable(enlace).map(RecuperacionPassword::getUsuarioCodigo);
    }
}
