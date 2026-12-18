package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Consultas simples de Spring Data + operaciones propias de UsuarioRepositoryPersonalizado. */
public interface UsuarioRepository extends MongoRepository<Usuario, String>, UsuarioRepositoryPersonalizado {
}
