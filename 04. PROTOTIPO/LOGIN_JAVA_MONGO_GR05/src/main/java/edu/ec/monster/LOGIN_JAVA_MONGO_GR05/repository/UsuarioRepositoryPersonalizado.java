package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import java.util.Optional;

/** Operaciones que necesitan MongoTemplate: $lookup y actualizaciones atomicas. */
public interface UsuarioRepositoryPersonalizado {

    Optional<Usuario> buscarCompletoPorCodigo(String codigoUsuario);

    Optional<Usuario> buscarActivoPorPersona(String codigoPersona);

    void registrarIntentoFallido(String codigoUsuario, int maximoIntentos);

    void reiniciarIntentos(String codigoUsuario);

    void desbloquearSiVencio(String codigoUsuario, int minutosBloqueo);

    void cambiarPassword(String codigoUsuario, String passwordHash);
}
