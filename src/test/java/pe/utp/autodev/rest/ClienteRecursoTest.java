package pe.utp.autodev.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.fachada.ClienteFacade;

/** Pruebas de la API REST de clientes: codigos HTTP correctos para cada caso. */
@ExtendWith(MockitoExtension.class)
class ClienteRecursoTest {

    @Mock
    private ClienteFacade clienteFacade;

    @Mock
    private UriInfo uriInfo;

    @InjectMocks
    private ClienteRecurso recurso;

    @Test
    void registrarDevuelve201ConLaDireccionDelNuevoCliente() {
        ClienteDTO creado = new ClienteDTO();
        creado.setId(9);
        when(clienteFacade.registrar(any())).thenReturn(creado);
        when(uriInfo.getAbsolutePathBuilder()).thenReturn(UriBuilder.fromUri("http://localhost/api/clientes"));

        Response r = recurso.registrar(new ClienteDTO(), uriInfo);

        assertEquals(201, r.getStatus());
        assertEquals("http://localhost/api/clientes/9", r.getLocation().toString());
    }

    @Test
    void buscarUnClienteQueNoExisteDevuelve404() {
        when(clienteFacade.buscar(99)).thenThrow(new NegocioException("El cliente no existe."));

        Response r = recurso.buscar(99);

        assertEquals(404, r.getStatus());
        assertEquals("application/problem+json", r.getMediaType().toString());
    }

    @Test
    void actualizarUsaElIdQueVieneEnLaUrl() {
        ClienteDTO datos = new ClienteDTO();
        datos.setId(1);

        recurso.actualizar(5, datos);

        ArgumentCaptor<ClienteDTO> enviado = ArgumentCaptor.forClass(ClienteDTO.class);
        verify(clienteFacade).actualizar(enviado.capture());
        assertEquals(5, enviado.getValue().getId());
    }

    @Test
    void unErrorDeNegocioSeDevuelveComo400ConElMensaje() {
        Response r = new ErrorNegocioMapper().toResponse(new NegocioException("El RUC ya está registrado."));

        assertEquals(400, r.getStatus());
        ErrorApi error = (ErrorApi) r.getEntity();
        assertEquals(400, error.getStatus());
        assertEquals("Bad Request", error.getTitle());
        assertEquals("El RUC ya está registrado.", error.getDetail());
    }

    @Test
    void patchLlamaALaActualizacionParcialConElIdDeLaUrl() {
        ClienteDTO cambios = new ClienteDTO();
        cambios.setTelefono("987654321");

        recurso.modificar(7, cambios);

        verify(clienteFacade).actualizarParcial(7, cambios);
    }

    @Test
    void sinJsonEnElCuerpoSeRechazaConUnErrorDeNegocio() {
        assertThrows(NegocioException.class, () -> recurso.registrar(null, uriInfo));
    }
}
