package mx.edu.utez.sistematickets.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Genera y verifica hashes de contraseñas con PBKDF2-HMAC-SHA256 (incluido en Java, sin librerías extra).
 *
 * Formato guardado en USUARIOS.PASSWORD_HASH:
 *   pbkdf2_sha256$<iteraciones>$<salt Base64>$<hash Base64>
 *
 * - La contraseña NUNCA se guarda en texto plano.
 * - Cada contraseña lleva su propio salt aleatorio: dos usuarios con la misma contraseña tienen hashes distintos.
 *
 * Uso (para UsuarioDAO / registro / login):
 *   String hash = PasswordHash.generar(passwordDelFormulario);                 // al registrar
 *   boolean ok  = PasswordHash.verificar(passwordDelFormulario, hashDeOracle); // al hacer login
 */

public final class PasswordHash {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2_sha256";
    private static final int ITERACIONES = 210_000;
    private static final int BYTES_SALT = 16;
    private static final int BITS_HASH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHash() {

    }

    /** Devuelve el texto que se guarda en PASSWORD_HASH. */
    public static String generar(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacia");
        }
        byte[] salt = new byte[BYTES_SALT];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password.toCharArray(), salt, ITERACIONES, BITS_HASH);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIJO + "$" + ITERACIONES + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }
    /** es true si la contraseña escrita corresponde al hash guardado en Oracle Cloud. */
    public static boolean verificar(String password, String hashGuardado) {
        if (password == null || hashGuardado == null) {
            return false;
        }
        String[] partes = hashGuardado.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])){
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] salt = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            byte[] calculado = pbkdf2(password.toCharArray(), salt, iteraciones, esperado.length * 8);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iteraciones, int bits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iteraciones, bits);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña", e);
        } finally {
            spec.clearPassword();
        }
    }
}
