package pe.utp.autodev.util;

import org.apache.commons.lang3.StringUtils;

/** Utilidades de texto basadas en Apache Commons Lang. */
public final class Textos {

    private Textos() {
    }

    /**
     * Quita espacios al inicio y al final y deja un solo espacio entre palabras.
     *
     * @param texto texto de entrada
     * @return texto normalizado o {@code null} si queda vacio
     */
    public static String normalizar(String texto) {
        String limpio = StringUtils.normalizeSpace(texto);
        return StringUtils.isEmpty(limpio) ? null : limpio;
    }

    /**
     * Prepara un dato ingresado por el usuario para escribirlo en el log sin permitir
     * que inserte lineas falsas (log injection).
     *
     * @param texto dato del usuario
     * @return texto sin saltos de linea y recortado a 100 caracteres
     */
    public static String paraLog(String texto) {
        if (texto == null) {
            return "null";
        }
        return StringUtils.abbreviate(texto.replaceAll("[\\r\\n\\t]", "_"), 100);
    }
}
