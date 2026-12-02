package pe.utp.autodev.util;

import org.apache.commons.lang3.StringUtils;

/** Ayudas para limpiar textos ingresados por el usuario (usa Apache Commons Lang). */
public final class Textos {

    private Textos() {
    }

    /**
     * Quita espacios al inicio y al final y deja un solo espacio entre palabras.
     * Ejemplo: "  Estudio   Perez " pasa a "Estudio Perez".
     *
     * @param texto texto ingresado
     * @return texto limpio, o null si quedo vacio
     */
    public static String normalizar(String texto) {
        String limpio = StringUtils.normalizeSpace(texto);
        return StringUtils.isEmpty(limpio) ? null : limpio;
    }
}
