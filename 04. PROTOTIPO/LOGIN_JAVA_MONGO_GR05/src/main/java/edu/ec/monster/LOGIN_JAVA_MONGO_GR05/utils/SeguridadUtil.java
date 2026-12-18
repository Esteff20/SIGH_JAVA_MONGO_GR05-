package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public final class SeguridadUtil {

    public static final String REQUISITOS_PASSWORD =
            "La contraseña debe tener mínimo 8 caracteres, una mayúscula, una minúscula, un número y un símbolo.";

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private SeguridadUtil() {
    }

    /** SHA-256 en hexadecimal: se usa para guardar el enlace de recuperacion sin exponerlo. */
    public static String sha256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("No se pudo inicializar SHA-256", ex);
        }
    }

    /** Enlace aleatorio de 32 bytes (64 caracteres hexadecimales). */
    public static String generarToken() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static boolean esPasswordFuerte(String password) {
        return password != null
                && password.length() >= 8
                && password.chars().anyMatch(Character::isUpperCase)
                && password.chars().anyMatch(Character::isLowerCase)
                && password.chars().anyMatch(Character::isDigit)
                && password.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
    }
}
