package pe.utp.autodev.rest;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cualquier otro error de la API: se guarda en el log y se responde un mensaje generico
 * sin detalles tecnicos (RF14).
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
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("mensaje", "El JSON enviado no es válido."))
                    .build();
        }
        if (ex instanceof WebApplicationException web) {
            return Response.status(web.getResponse().getStatus())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("mensaje", "Solicitud no válida."))
                    .build();
        }
        LOG.error("Error inesperado en la API REST", ex);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("mensaje", "No se pudo completar la operación."))
                .build();
    }
}
