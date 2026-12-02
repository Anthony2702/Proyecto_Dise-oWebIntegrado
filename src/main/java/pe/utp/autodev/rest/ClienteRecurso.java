package pe.utp.autodev.rest;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.Map;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.fachada.ClienteFacade;

/**
 * API REST de clientes (controlador REST). Recibe y devuelve JSON.
 * No tiene reglas propias: llama a la misma ClienteFacade que usan las pantallas JSF.
 *
 * GET  /api/clientes       lista todos            -> 200
 * GET  /api/clientes/{id}  un cliente             -> 200 o 404
 * POST /api/clientes       registra uno nuevo     -> 201 + Location, o 400 si hay error
 * PUT  /api/clientes/{id}  actualiza sus datos    -> 200 o 400
 */
@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class ClienteRecurso {

    @Inject
    private ClienteFacade clienteFacade;

    /** @return todos los clientes */
    @GET
    public List<ClienteDTO> listar() {
        return clienteFacade.listar();
    }

    /**
     * @param id identificador del cliente
     * @return el cliente o 404 si no existe
     */
    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Integer id) {
        try {
            return Response.ok(clienteFacade.buscar(id)).build();
        } catch (NegocioException ex) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("mensaje", ex.getMessage())).build();
        }
    }

    /**
     * Registra un cliente. Si hay un error de negocio, ErrorNegocioMapper responde 400.
     *
     * @param datos cliente en JSON
     * @param uriInfo datos de la URL (para armar la direccion del nuevo cliente)
     * @return 201 Created con el cliente y su direccion en la cabecera Location
     */
    @POST
    public Response registrar(ClienteDTO datos, @Context UriInfo uriInfo) {
        ClienteDTO creado = clienteFacade.registrar(datos);
        URI ubicacion = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creado.getId())).build();
        return Response.created(ubicacion).entity(creado).build();
    }

    /**
     * Actualiza razon social, contacto, correo y telefono (el RUC no cambia).
     *
     * @param id cliente a actualizar (viene en la URL)
     * @param datos nuevos datos en JSON
     * @return el cliente actualizado
     */
    @PUT
    @Path("/{id}")
    public ClienteDTO actualizar(@PathParam("id") Integer id, ClienteDTO datos) {
        datos.setId(id);
        return clienteFacade.actualizar(datos);
    }
}
