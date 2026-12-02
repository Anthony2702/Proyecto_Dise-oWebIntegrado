package pe.utp.autodev.rest;

import jakarta.ws.rs.core.Response;

/**
 * Error de la API en el formato estandar RFC 7807 ("Problem Details").
 * Todas las respuestas de error de la API tienen la misma forma, por ejemplo:
 * {"type":"about:blank","title":"Not Found","status":404,"detail":"El cliente no existe."}
 * y se envian con el tipo de contenido application/problem+json.
 */
public class ErrorApi {

    /** Tipo de contenido que define el RFC 7807 para los errores. */
    public static final String TIPO_PROBLEMA = "application/problem+json";

    private String type = "about:blank";
    private String title;
    private int status;
    private String detail;

    /** Constructor vacio (lo necesita JSON-B). */
    public ErrorApi() {
    }

    /**
     * @param estado codigo HTTP del error
     * @param detalle mensaje para quien usa la API
     */
    public ErrorApi(Response.Status estado, String detalle) {
        this.title = estado.getReasonPhrase();
        this.status = estado.getStatusCode();
        this.detail = detalle;
    }

    /**
     * Arma la respuesta HTTP de error que usan los recursos y los ExceptionMapper.
     *
     * @param estado codigo HTTP del error (400, 404, 500...)
     * @param detalle mensaje para quien usa la API
     * @return respuesta con el error en formato RFC 7807
     */
    public static Response responder(Response.Status estado, String detalle) {
        return Response.status(estado)
                .type(TIPO_PROBLEMA)
                .entity(new ErrorApi(estado, detalle))
                .build();
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
}
