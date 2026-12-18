package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.servicio;

import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.RecuperacionPassword;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.modelo.Usuario;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository.PersonaRepository;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository.RecuperacionPasswordRepository;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.repository.UsuarioRepository;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.utils.PasswordHasher;
import edu.ec.monster.LOGIN_JAVA_MONGO_GR05.utils.SeguridadUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Recuperación de contraseña por correo (RF-SEG-005). */
@Service
public class RecuperacionPasswordServicio {

    private static final int MINUTOS_VIGENCIA = 30;
    private static final int MAX_ENLACES_VENTANA = 5;
    private static final int HORAS_VENTANA = 5;

    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecuperacionPasswordRepository recuperacionRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String correoEmisor;

    public RecuperacionPasswordServicio(PersonaRepository personaRepository,
            UsuarioRepository usuarioRepository,
            RecuperacionPasswordRepository recuperacionRepository,
            ObjectProvider<JavaMailSender> mailSenderProvider) {
        this.personaRepository = personaRepository;
        this.usuarioRepository = usuarioRepository;
        this.recuperacionRepository = recuperacionRepository;
        this.mailSender = mailSenderProvider.getIfAvailable();
    }

    /** Devuelve false solo si se superó el límite; un correo inexistente responde igual que uno válido. */
    public boolean solicitarRecuperacion(String correo) {
        if (correo == null || correo.isBlank()) {
            return true;
        }

        // El correo vive en personas: primero la persona y luego su usuario activo
        Optional<Usuario> usuarioEncontrado = personaRepository.findByEmail(correo.trim().toLowerCase(Locale.ROOT))
                .flatMap(persona -> usuarioRepository.buscarActivoPorPersona(persona.getCodigoPersona()));
        if (usuarioEncontrado.isEmpty()) {
            return true;
        }

        Usuario usuario = usuarioEncontrado.get();
        long enlacesRecientes = recuperacionRepository.countByUsuarioCodigoAndFechaCreacionAfter(
                usuario.getCodigoUsuario(), LocalDateTime.now().minusHours(HORAS_VENTANA));
        if (enlacesRecientes >= MAX_ENLACES_VENTANA) {
            return false;
        }

        String token = SeguridadUtil.generarToken();
        RecuperacionPassword enlace = new RecuperacionPassword();
        enlace.setUsuarioCodigo(usuario.getCodigoUsuario());
        enlace.setTokenHash(SeguridadUtil.sha256(token));
        enlace.setFechaCreacion(LocalDateTime.now());
        enlace.setFechaExpiracion(LocalDateTime.now().plusMinutes(MINUTOS_VIGENCIA));
        enlace.setUsado(false);
        recuperacionRepository.insert(enlace);

        enviarCorreo(usuario.getPersona().getEmail(), construirEnlace(token));
        return true;
    }

    public boolean tokenValido(String token) {
        return token != null && !token.isBlank()
                && recuperacionRepository.existsByTokenHashAndUsadoFalseAndFechaExpiracionAfter(
                        SeguridadUtil.sha256(token.trim()), LocalDateTime.now());
    }

    public boolean restablecerPassword(String token, String password, String confirmacion) {
        if (token == null || token.isBlank() || !SeguridadUtil.esPasswordFuerte(password) || !password.equals(confirmacion)) {
            return false;
        }

        // 1) Consumir el enlace (atomico)  2) Guardar la nueva contraseña del usuario
        Optional<String> codigoUsuario = recuperacionRepository.consumir(SeguridadUtil.sha256(token.trim()));
        if (codigoUsuario.isEmpty()) {
            return false;
        }

        usuarioRepository.cambiarPassword(codigoUsuario.get(), PasswordHasher.crear(password));
        return true;
    }

    private String construirEnlace(String token) {
        return ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/restablecer-password")
                .queryParam("token", token)
                .toUriString();
    }

    private void enviarCorreo(String destino, String enlace) {
        if (mailSender == null || correoEmisor == null || correoEmisor.isBlank()) {
            System.out.println("Enlace de recuperación para " + destino + ": " + enlace);
            return;
        }

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, false, "UTF-8");
            helper.setFrom(correoEmisor);
            helper.setTo(destino);
            helper.setSubject("Recuperación de contraseña - SIGH");
            helper.setText("<p>Recibimos una solicitud para restablecer tu contraseña del SIGH.</p>"
                    + "<p><a href=\"" + enlace + "\">Restablecer contraseña</a></p>"
                    + "<p>El enlace es de un solo uso y vence en " + MINUTOS_VIGENCIA
                    + " minutos. Si no lo solicitaste, ignora este mensaje.</p>", true);
            mailSender.send(mensaje);
        } catch (MailException | MessagingException ex) {
            System.out.println("No se pudo enviar el correo de recuperación a " + destino + ": " + ex.getMessage());
        }
    }
}
