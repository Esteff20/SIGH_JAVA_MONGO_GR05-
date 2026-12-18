package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.RecuperacionPassword;
import java.time.LocalDateTime;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RecuperacionPasswordRepository
        extends MongoRepository<RecuperacionPassword, String>, RecuperacionPasswordRepositoryPersonalizado {

    // countDocuments({ usuarioCodigo: ?, fechaCreacion: { $gt: ? } })
    long countByUsuarioCodigoAndFechaCreacionAfter(String usuarioCodigo, LocalDateTime fechaCreacion);

    // Enlace vigente: no usado y sin vencer
    boolean existsByTokenHashAndUsadoFalseAndFechaExpiracionAfter(String tokenHash, LocalDateTime ahora);
}
