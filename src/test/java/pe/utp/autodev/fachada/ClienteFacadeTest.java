package pe.utp.autodev.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.excepcion.NegocioException;

/**
 * Pruebas unitarias de ClienteFacade (TDD). El DAO es un "mock" de Mockito:
 * no se usa base de datos, solo se revisan las reglas de negocio.
 */
@ExtendWith(MockitoExtension.class)
class ClienteFacadeTest {

    @Mock
    private ClienteDAO clienteDAO;

    @InjectMocks
    private ClienteFacade facade;

    private static ClienteDTO clienteValido() {
        ClienteDTO d = new ClienteDTO();
        d.setRuc("20512345678");
        d.setRazonSocial("  Estudio   Contable Perez SAC ");
        d.setContacto("Marco Perez");
        d.setCorreo("mperez@ecperez.pe");
        d.setTelefono("958471203");
        return d;
    }

    @Test
    void registraUnClienteValidoConLaFechaDeHoy() {
        when(clienteDAO.existeRuc("20512345678")).thenReturn(false);

        facade.registrar(clienteValido());

        ArgumentCaptor<Cliente> guardado = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteDAO).guardar(guardado.capture());
        assertEquals("Estudio Contable Perez SAC", guardado.getValue().getRazonSocial());
        assertEquals(LocalDate.now(), guardado.getValue().getFechaRegistro());
    }

    @Test
    void rechazaUnRucQueYaExiste() {
        when(clienteDAO.existeRuc("20512345678")).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class, () -> facade.registrar(clienteValido()));

        assertTrue(ex.getMessage().contains("ya está registrado"));
        verify(clienteDAO, never()).guardar(any());
    }

    @Test
    void rechazaUnRucConFormatoInvalido() {
        ClienteDTO d = clienteValido();
        d.setRuc("123");

        assertThrows(NegocioException.class, () -> facade.registrar(d));
        verify(clienteDAO, never()).guardar(any());
    }

    @Test
    void exigeRazonSocialContactoYCorreoValido() {
        when(clienteDAO.existeRuc(any())).thenReturn(false);

        ClienteDTO sinRazon = clienteValido();
        sinRazon.setRazonSocial("   ");
        assertThrows(NegocioException.class, () -> facade.registrar(sinRazon));

        ClienteDTO sinContacto = clienteValido();
        sinContacto.setContacto(null);
        assertThrows(NegocioException.class, () -> facade.registrar(sinContacto));

        ClienteDTO correoMalo = clienteValido();
        correoMalo.setCorreo("sin-arroba.pe");
        assertThrows(NegocioException.class, () -> facade.registrar(correoMalo));
    }

    @Test
    void elTelefonoEsOpcional() {
        when(clienteDAO.existeRuc(any())).thenReturn(false);
        ClienteDTO d = clienteValido();
        d.setTelefono("");

        facade.registrar(d);

        ArgumentCaptor<Cliente> guardado = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteDAO).guardar(guardado.capture());
        assertNull(guardado.getValue().getTelefono());
    }

    @Test
    void alEditarNoCambiaElRuc() {
        Cliente existente = new Cliente();
        existente.setId(3);
        existente.setRuc("20512345678");
        when(clienteDAO.buscarPorId(3)).thenReturn(Optional.of(existente));

        ClienteDTO cambios = clienteValido();
        cambios.setId(3);
        cambios.setRuc("20100047218");
        cambios.setTelefono("911222333");

        ClienteDTO resultado = facade.actualizar(cambios);

        assertEquals("20512345678", resultado.getRuc());
        assertEquals("911222333", resultado.getTelefono());
        verify(clienteDAO).actualizar(existente);
    }

    @Test
    void laRevisionDelRucDiceSiEstaDisponible() {
        when(clienteDAO.existeRuc("20512345678")).thenReturn(true);
        when(clienteDAO.existeRuc("20611122233")).thenReturn(false);

        assertTrue(facade.revisarRuc("123").contains("11 dígitos"));
        assertTrue(facade.revisarRuc("20512345678").contains("ya está registrado"));
        assertNull(facade.revisarRuc("20611122233"));
    }

    @Test
    void laActualizacionParcialSoloCambiaLosCamposEnviados() {
        Cliente existente = new Cliente();
        existente.setId(3);
        existente.setRuc("20512345678");
        existente.setRazonSocial("Estudio Contable Perez SAC");
        existente.setContacto("Marco Perez");
        existente.setCorreo("mperez@ecperez.pe");
        existente.setTelefono("958471203");
        when(clienteDAO.buscarPorId(3)).thenReturn(Optional.of(existente));
        ClienteDTO cambios = new ClienteDTO();
        cambios.setTelefono("987654321");

        ClienteDTO resultado = facade.actualizarParcial(3, cambios);

        assertEquals("987654321", resultado.getTelefono());
        assertEquals("Marco Perez", resultado.getContacto());
        assertEquals("Estudio Contable Perez SAC", resultado.getRazonSocial());
    }
}
