package pe.utp.autodev.util;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

/**
 * Resumen y verificacion de claves con BCrypt (con sal aleatoria y costo 10).
 * La base de datos nunca guarda la clave en texto plano.
 */
public final class Claves {

    private static final int COSTO = 10;

    private Claves() {
    }

    /**
     * @param clave clave en texto plano
     * @return resumen BCrypt de 60 caracteres
     */
    public static String resumir(String clave) {
        return BCrypt.withDefaults().hashToString(COSTO, clave.toCharArray());
    }

    /**
     * @param clave clave escrita por el usuario
     * @param resumen resumen BCrypt guardado
     * @return {@code true} si la clave corresponde al resumen
     */
    public static boolean coincide(String clave, String resumen) {
        if (clave == null || resumen == null || !resumen.startsWith("$2") || resumen.length() != 60) {
            return false;
        }
        return BCrypt.verifyer()
                .verify(clave.getBytes(StandardCharsets.UTF_8), resumen.getBytes(StandardCharsets.UTF_8))
                .verified;
    }
}
