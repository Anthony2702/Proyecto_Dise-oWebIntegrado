package pe.utp.autodev.rest;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cualquier otro error de la API: se guarda en el log y se responde un mensaje generico
 * sin detalles tecnicos (RF14), en formato RFC 7807 (ver ErrorApi).
 * - JSON mal escrito: 400 (el error es de quien llama a la API).
 * - Errores propios de JAX-RS (404, 405...): mantienen su codigo.
 * - Lo demas: 500.
 */
@Provider
public class ErrorGeneralMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = LoggerFactory.getLogger(ErrorGeneralMapper.class);

    @Override
    public Response toResponse(Exception ex) {
        if (ex instanceof ProcessingException) {
            return ErrorApi.responder(Response.Status.BAD_REQUEST, "El JSON enviado no es válido.");
        }
        if (ex instanceof WebApplicationException web) {
            Response.Status estado = Response.Status.fromStatusCode(web.getResponse().getStatus());
            if (estado == null) {
                estado = Response.Status.BAD_REQUEST;
            }
            return ErrorApi.responder(estado, "Solicitud no válida.");
        }
        LOG.error("Error inesperado en la API REST", ex);
        return ErrorApi.responder(Response.Status.INTERNAL_SERVER_ERROR, "No se pudo completar la operación.");
    }
}
