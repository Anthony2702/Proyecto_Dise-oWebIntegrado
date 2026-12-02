package pe.utp.autodev.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import pe.utp.autodev.excepcion.NegocioException;

/**
 * Convierte un error de negocio (por ejemplo "El RUC ya está registrado") en una
 * respuesta 400 Bad Request con el mensaje en JSON: {"mensaje": "..."}.
 */
@Provider
public class ErrorNegocioMapper implements ExceptionMapper<NegocioException> {

    @Override
    public Response toResponse(NegocioException ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("mensaje", ex.getMessage()))
                .build();
    }
}
