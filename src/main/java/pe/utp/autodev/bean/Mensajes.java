package pe.utp.autodev.bean;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

/** Atajos para mostrar mensajes verdes (exito) o rojos (error) en la pantalla. */
final class Mensajes {

    private Mensajes() {
    }

    /** @param texto mensaje de exito */
    static void exito(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, texto, texto));
    }

    /** @param texto mensaje de error */
    static void error(String texto) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, texto));
    }

    /** Mensaje para errores inesperados: no muestra detalles tecnicos al usuario (RF14). */
    static void errorInesperado() {
        error("No se pudo completar la operación. Intente nuevamente o contacte al administrador.");
    }
}
