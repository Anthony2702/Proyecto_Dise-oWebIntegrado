package pe.utp.autodev.rest;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.fachada.LicenciaFacade;

/**
 * API REST de licencias (solo lectura).
 *
 * GET /api/licencias                         todas las licencias
 * GET /api/licencias/vencimientos?dias=30    vencidas y por vencer en los proximos dias
 */
@Path("/licencias")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class LicenciaRecurso {

    @Inject
    private LicenciaFacade licenciaFacade;

    /** @return todas las licencias con su nivel de alerta */
    @GET
    public List<LicenciaDTO> listar() {
        return licenciaFacade.listar();
    }

    /**
     * @param dias dias hacia adelante (por defecto 30)
     * @return licencias que vencen en ese plazo
     */
    @GET
    @Path("/vencimientos")
    public List<LicenciaDTO> vencimientos(@QueryParam("dias") @DefaultValue("30") int dias) {
        return licenciaFacade.listarVencimientos(dias);
    }
}
