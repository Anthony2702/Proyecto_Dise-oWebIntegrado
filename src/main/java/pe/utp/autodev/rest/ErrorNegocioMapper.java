package pe.utp.autodev.rest;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import pe.utp.autodev.excepcion.NegocioException;

/**
 * Convierte un error de negocio (por ejemplo "El RUC ya está registrado") en una
 * respuesta 400 Bad Request con el error en formato RFC 7807 (ver ErrorApi).
 */
@Provider
public class ErrorNegocioMapper implements ExceptionMapper<NegocioException> {

    @Override
    public Response toResponse(NegocioException ex) {
        return ErrorApi.responder(Response.Status.BAD_REQUEST, ex.getMessage());
    }
}
