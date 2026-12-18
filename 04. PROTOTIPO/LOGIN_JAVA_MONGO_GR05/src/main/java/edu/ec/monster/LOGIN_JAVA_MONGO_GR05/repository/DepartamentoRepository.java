package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Departamento;
import org.springframework.data.mongodb.repository.MongoRepository;

/** Reemplaza a DepartamentoDAO (JDBC + MariaDB). findById, insert... vienen de MongoRepository. */
public interface DepartamentoRepository extends MongoRepository<Departamento, String>, DepartamentoRepositoryPersonalizado {
}
