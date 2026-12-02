package pe.utp.autodev.bean;

import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import java.io.IOException;
import java.io.UncheckedIOException;

/** Envia un archivo Excel al navegador para que el usuario lo descargue. */
final class Descarga {

    private static final String TIPO_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private Descarga() {
    }

    /**
     * Escribe el archivo en la respuesta y le dice a JSF que ya no dibuje la pagina.
     *
     * @param archivo contenido del Excel
     * @param nombre nombre con el que se descarga (por ejemplo licencias.xlsx)
     */
    static void excel(byte[] archivo, String nombre) {
        FacesContext contexto = FacesContext.getCurrentInstance();
        ExternalContext respuesta = contexto.getExternalContext();
        respuesta.responseReset();
        respuesta.setResponseContentType(TIPO_EXCEL);
        respuesta.setResponseContentLength(archivo.length);
        respuesta.setResponseHeader("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
        try {
            respuesta.getResponseOutputStream().write(archivo);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        contexto.responseComplete();
    }
}
