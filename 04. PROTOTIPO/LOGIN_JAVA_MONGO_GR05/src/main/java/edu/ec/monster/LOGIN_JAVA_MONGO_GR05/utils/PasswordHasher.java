package edu.ec.monster.LOGIN_JAVA_MONGO_GR05.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Contrasenas con PBKDF2-HMAC-SHA256 (RNF-SEG-002).
 * Formato guardado en usuarios.passwordHash: PBKDF2$iteraciones$salt$hash
 * Es el mismo formato del script de MongoDB y de la version .NET.
 */
public final class PasswordHasher {

    private static final int ITERACIONES = 100000;
    private static final int BYTES_SALT = 16;
    private static final int BYTES_HASH = 32;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private PasswordHasher() {
    }

    public static String crear(String password) {
        byte[] salt = new byte[BYTES_SALT];
        ALEATORIO.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, ITERACIONES, BYTES_HASH);
        Base64.Encoder base64 = Base64.getEncoder();
        return "PBKDF2$" + ITERACIONES + "$" + base64.encodeToString(salt) + "$" + base64.encodeToString(hash);
    }

    public static boolean verificar(String password, String guardado) {
        String[] partes = guardado == null ? new String[0] : guardado.split("\\$");
        if (password == null || partes.length != 4 || !"PBKDF2".equals(partes[0])) {
            return false;
        }

        try {
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = pbkdf2(password, salt, iteraciones, esperado.length);
            // Comparacion en tiempo constante para no revelar informacion por tiempo de respuesta
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iteraciones, int bytes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iteraciones, bytes * 8);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo calcular PBKDF2", ex);
        }
    }
}
