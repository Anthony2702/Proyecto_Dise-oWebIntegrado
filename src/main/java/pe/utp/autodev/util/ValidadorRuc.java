package pe.utp.autodev.util;

import com.google.common.base.CharMatcher;
import com.google.common.collect.ImmutableSet;

/**
 * Valida un RUC peruano: 11 digitos, prefijo de contribuyente valido y digito
 * verificador segun el algoritmo modulo 11 de SUNAT.
 */
public final class ValidadorRuc {

    private static final int[] PESOS = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
    private static final ImmutableSet<String> PREFIJOS = ImmutableSet.of("10", "15", "16", "17", "20");
    private static final CharMatcher DIGITOS = CharMatcher.inRange('0', '9');

    private ValidadorRuc() {
    }

    /**
     * @param ruc texto a validar (no se recortan espacios)
     * @return {@code true} si es un RUC valido
     */
    public static boolean esValido(String ruc) {
        if (ruc == null || ruc.length() != 11 || !DIGITOS.matchesAllOf(ruc)) {
            return false;
        }
        if (!PREFIJOS.contains(ruc.substring(0, 2))) {
            return false;
        }
        return digitoVerificador(ruc) == ruc.charAt(10) - '0';
    }

    /**
     * Calcula el digito verificador a partir de los 10 primeros digitos.
     *
     * @param ruc RUC con al menos 10 digitos
     * @return digito verificador esperado (0 a 9)
     */
    static int digitoVerificador(String ruc) {
        int suma = 0;
        for (int i = 0; i < PESOS.length; i++) {
            suma += (ruc.charAt(i) - '0') * PESOS[i];
        }
        int digito = 11 - (suma % 11);
        if (digito == 10) {
            return 0;
        }
        return digito == 11 ? 1 : digito;
    }
}
