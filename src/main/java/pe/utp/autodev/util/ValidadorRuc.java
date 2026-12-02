package pe.utp.autodev.util;

import com.google.common.base.CharMatcher;

/**
 * Valida el formato de un RUC peruano (RF06).
 * Un RUC valido tiene 11 digitos y empieza con 10 (persona natural) o con 15, 16, 17 o 20 (empresas).
 */
public final class ValidadorRuc {

    private ValidadorRuc() {
    }

    /**
     * @param ruc texto a revisar
     * @return true si tiene el formato de un RUC
     */
    public static boolean esValido(String ruc) {
        if (ruc == null || ruc.length() != 11) {
            return false;
        }
        // Guava: CharMatcher revisa que todos los caracteres sean digitos
        if (!CharMatcher.inRange('0', '9').matchesAllOf(ruc)) {
            return false;
        }
        String prefijo = ruc.substring(0, 2);
        return prefijo.equals("10") || prefijo.equals("15") || prefijo.equals("16")
                || prefijo.equals("17") || prefijo.equals("20");
    }
}
