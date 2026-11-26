package pe.utp.autodev.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.persistencia.UnidadDeTrabajoDirecta;

@ExtendWith(MockitoExtension.class)
class ClienteFacadeTest {

    private static final Clock RELOJ = Clock.fixed(
            LocalDate.of(2026, 11, 26).atStartOfDay(ZoneId.of("America/Lima")).toInstant(),
            ZoneId.of("America/Lima"));

    @Mock
    private ClienteDAO dao;

    private ClienteFacade facade;

    @BeforeEach
    void crear() {
        facade = new ClienteFacade(dao, new UnidadDeTrabajoDirecta(), RELOJ);
    }

    private static ClienteDTO valido() {
        ClienteDTO d = new ClienteDTO();
        d.setRuc("20512345671");
        d.setRazonSocial("  Estudio   Contable Perez SAC ");
        d.setContacto("Marco Perez");
        d.setCorreo("mperez@ecperez.pe");
        d.setTelefono("958471203");
        return d;
    }

    @Test
    void registraUnClienteValidoConFechaDeHoyYDatosNormalizados() {
        when(dao.existeRuc("20512345671")).thenReturn(false);
        when(dao.guardar(any())).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setId(10);
            return c;
        });

        ClienteDTO creado = facade.registrar(valido());

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(dao).guardar(captor.capture());
        Cliente guardado = captor.getValue();
        assertEquals("Estudio Contable Perez SAC", guardado.getRazonSocial());
        assertEquals(LocalDate.of(2026, 11, 26), guardado.getFechaRegistro());
        assertEquals(EstadoRegistro.ACTIVO, guardado.getEstado());
        assertEquals(10, creado.getId());
    }

    @Test
    void rechazaUnRucDuplicado() {
        when(dao.existeRuc("20512345671")).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class, () -> facade.registrar(valido()));

        assertTrue(ex.getMessage().contains("ya esta registrado"));
        verify(dao, never()).guardar(any());
    }

    @Test
    void rechazaUnRucInvalido() {
        ClienteDTO d = valido();
        d.setRuc("20512345678");

        NegocioException ex = assertThrows(NegocioException.class, () -> facade.registrar(d));

        assertTrue(ex.getMessage().contains("RUC"));
        verify(dao, never()).guardar(any());
    }

    @Test
    void exigeRazonSocialYContacto() {
        ClienteDTO d = valido();
        d.setRazonSocial("   ");
        assertThrows(NegocioException.class, () -> facade.registrar(d));

        ClienteDTO d2 = valido();
        d2.setContacto(null);
        assertThrows(NegocioException.class, () -> facade.registrar(d2));
    }

    @Test
    void rechazaCorreoYTelefonoConFormatoInvalido() {
        ClienteDTO d = valido();
        d.setCorreo("sin-arroba.pe");
        assertThrows(NegocioException.class, () -> facade.registrar(d));

        ClienteDTO d2 = valido();
        d2.setTelefono("12ab");
        assertThrows(NegocioException.class, () -> facade.registrar(d2));
    }

    @Test
    void elTelefonoEsOpcional() {
        ClienteDTO d = valido();
        d.setTelefono("");
        when(dao.existeRuc(any())).thenReturn(false);
        when(dao.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        facade.registrar(d);

        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(dao).guardar(captor.capture());
        assertEquals(null, captor.getValue().getTelefono());
    }

    @Test
    void actualizaLosDatosDeContactoPeroNoElRuc() {
        Cliente existente = new Cliente();
        existente.setId(3);
        existente.setRuc("20512345671");
        existente.setRazonSocial("Perez SAC");
        when(dao.buscarPorId(3)).thenReturn(Optional.of(existente));

        ClienteDTO cambios = valido();
        cambios.setId(3);
        cambios.setRuc("20100047218");
        cambios.setTelefono("911222333");

        ClienteDTO resultado = facade.actualizar(cambios);

        assertEquals("20512345671", resultado.getRuc());
        assertEquals("911222333", resultado.getTelefono());
        assertEquals("Estudio Contable Perez SAC", resultado.getRazonSocial());
    }

    @Test
    void actualizarUnClienteInexistenteFalla() {
        when(dao.buscarPorId(99)).thenReturn(Optional.empty());
        ClienteDTO d = valido();
        d.setId(99);

        assertThrows(NegocioException.class, () -> facade.actualizar(d));
    }
}
