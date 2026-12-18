package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Persona;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PersonaRepository extends MongoRepository<Persona, String> {

    // db.personas.findOne({ email: ? })  -> usa el indice unico ux_personas_email
    Optional<Persona> findByEmail(String email);
}
