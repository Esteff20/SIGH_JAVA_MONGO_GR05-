package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import java.util.Optional;

public interface RecuperacionPasswordRepositoryPersonalizado {

    /** Marca el enlace como usado y devuelve el codigo del usuario al que pertenece. */
    Optional<String> consumir(String tokenHash);
}
