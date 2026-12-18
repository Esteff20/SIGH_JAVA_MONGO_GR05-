package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository.UsuarioRepository;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.utils.PasswordHasher;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServicio {

    private static final int MAXIMO_INTENTOS = 3;
    private static final int MINUTOS_BLOQUEO = 15;

    private final UsuarioRepository usuarioRepository;

    public UsuarioServicio(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> buscarPorCodigo(String codigoUsuario) {
        return usuarioRepository.buscarCompletoPorCodigo(codigoUsuario);
    }

    /** Reglas del CU-01 y RF-SEG-001 del ERS. */
    public Optional<Usuario> autenticar(String codigoUsuario, String password) {
        if (codigoUsuario == null || codigoUsuario.isBlank() || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        String codigo = codigoUsuario.trim();
        usuarioRepository.desbloquearSiVencio(codigo, MINUTOS_BLOQUEO);

        Optional<Usuario> usuarioEncontrado = usuarioRepository.buscarCompletoPorCodigo(codigo);
        if (usuarioEncontrado.isEmpty()) {
            return Optional.empty();
        }

        Usuario usuario = usuarioEncontrado.get();
        if (!PasswordHasher.verificar(password, usuario.getPasswordHash())) {
            usuarioRepository.registrarIntentoFallido(usuario.getCodigoUsuario(), MAXIMO_INTENTOS);
            return Optional.empty();
        }

        if (!usuario.isActivo()) {
            throw new CuentaNoDisponibleException();
        }

        if (usuario.getIntentosFallidos() > 0) {
            usuarioRepository.reiniciarIntentos(usuario.getCodigoUsuario());
        }

        return Optional.of(usuario);
    }
}
