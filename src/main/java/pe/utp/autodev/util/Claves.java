package pe.utp.autodev.util;

import at.favre.lib.crypto.bcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

/**
 * Guarda y verifica claves con BCrypt (correccion pendiente del APF1).
 * La base de datos guarda solo el "resumen" de 60 caracteres, nunca la clave real.
 */
public final class Claves {

    /** Costo de BCrypt: mientras mas alto, mas dificil de adivinar (10 es el estandar). */
    private static final int COSTO = 10;

    private Claves() {
    }

    /**
     * @param clave clave en texto plano
     * @return resumen BCrypt para guardar en la base de datos
     */
    public static String resumir(String clave) {
        return BCrypt.withDefaults().hashToString(COSTO, clave.toCharArray());
    }

    /**
     * @param clave clave que escribio el usuario
     * @param resumen resumen guardado en la base de datos
     * @return true si la clave es correcta
     */
    public static boolean coincide(String clave, String resumen) {
        if (clave == null || resumen == null || !resumen.startsWith("$2")) {
            return false;
        }
        return BCrypt.verifyer()
                .verify(clave.getBytes(StandardCharsets.UTF_8), resumen.getBytes(StandardCharsets.UTF_8))
                .verified;
    }
}
