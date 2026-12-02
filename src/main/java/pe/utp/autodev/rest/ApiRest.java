package pe.utp.autodev.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activa la API REST (Jersey) en la ruta /api.
 * Jersey busca solo las clases con @Path (ClienteRecurso, LicenciaRecurso) y los @Provider.
 *
 * Ejemplos: GET /api/clientes, POST /api/clientes, PUT /api/clientes/3,
 * GET /api/licencias/vencimientos?dias=30
 */
@ApplicationPath("/api")
public class ApiRest extends Application {
}
