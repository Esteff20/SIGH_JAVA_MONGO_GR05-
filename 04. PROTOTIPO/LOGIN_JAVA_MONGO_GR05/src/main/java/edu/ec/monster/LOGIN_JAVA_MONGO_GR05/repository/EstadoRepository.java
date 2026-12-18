package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Estado;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EstadoRepository extends MongoRepository<Estado, String> {
}
