package pe.utp.autodev.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dao.ProductoDAO;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.dto.NivelAlerta;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Licencia;
import pe.utp.autodev.entidad.Producto;
import pe.utp.autodev.entidad.Rol;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.persistencia.UnidadDeTrabajoDirecta;

@ExtendWith(MockitoExtension.class)
class LicenciaFacadeTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 26);
    private static final Clock RELOJ = Clock.fixed(
            HOY.atStartOfDay(ZoneId.of("America/Lima")).toInstant(), ZoneId.of("America/Lima"));

    @Mock private LicenciaDAO licencias;
    @Mock private ClienteDAO clientes;
    @Mock private ProductoDAO productos;

    private LicenciaFacade facade;
    private Cliente cliente;
    private Producto producto;

    @BeforeEach
    void crear() {
        facade = new LicenciaFacade(licencias, clientes, productos, new UnidadDeTrabajoDirecta(), RELOJ, 30);
        cliente = new Cliente();
        cliente.setId(1);
        producto = new Producto();
        producto.setId(2);
        producto.setPrecioAnual(new BigDecimal("950.00"));
    }

    private static UsuarioSesionDTO usuario(Rol rol) {
        return new UsuarioSesionDTO(1, "Prueba", "prueba@autodev.pe", rol);
    }

    @Test
    void asignaUnaLicenciaAnualConElPrecioDelProducto() {
        when(clientes.buscarPorId(1)).thenReturn(Optional.of(cliente));
        when(productos.buscarPorId(2)).thenReturn(Optional.of(producto));
        when(licencias.existeVigente(1, 2)).thenReturn(false);
        when(licencias.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        facade.asignar(1, 2, LocalDate.of(2026, 12, 1));

        ArgumentCaptor<Licencia> captor = ArgumentCaptor.forClass(Licencia.class);
        verify(licencias).guardar(captor.capture());
        assertEquals(LocalDate.of(2027, 12, 1), captor.getValue().getFechaFin());
        assertEquals(new BigDecimal("950.00"), captor.getValue().getMontoContrato());
    }

    @Test
    void noAsignaSiElClienteYaTieneEseProductoVigente() {
        when(clientes.buscarPorId(1)).thenReturn(Optional.of(cliente));
        when(productos.buscarPorId(2)).thenReturn(Optional.of(producto));
        when(licencias.existeVigente(1, 2)).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class,
                () -> facade.asignar(1, 2, HOY));

        assertTrue(ex.getMessage().contains("ya tiene"));
        verify(licencias, never()).guardar(any());
    }

    @Test
    void noAsignaAClientesOProductosInactivos() {
        cliente.setEstado(EstadoRegistro.INACTIVO);
        when(clientes.buscarPorId(1)).thenReturn(Optional.of(cliente));

        assertThrows(NegocioException.class, () -> facade.asignar(1, 2, HOY));
        verify(licencias, never()).guardar(any());
    }

    @Test
    void exigeClienteProductoYFecha() {
        assertThrows(NegocioException.class, () -> facade.asignar(null, 2, HOY));
        assertThrows(NegocioException.class, () -> facade.asignar(1, null, HOY));
        assertThrows(NegocioException.class, () -> facade.asignar(1, 2, null));
    }

    @Test
    void noAceptaUnaFechaDeInicioDeMasDeUnAnioAtras() {
        assertThrows(NegocioException.class, () -> facade.asignar(1, 2, HOY.minusYears(1).minusDays(1)));
    }

    @Test
    void clasificaLosVencimientosPorNivelDeAlerta() {
        when(licencias.listarQueVencenHasta(HOY.plusDays(60))).thenReturn(List.of(
                dto(HOY.minusDays(3), EstadoLicencia.VENCIDA),
                dto(HOY.plusDays(10), EstadoLicencia.VIGENTE),
                dto(HOY.plusDays(45), EstadoLicencia.VIGENTE)));

        List<LicenciaDTO> lista = facade.listarVencimientos(60);

        assertEquals(List.of(-3L, 10L, 45L), lista.stream().map(LicenciaDTO::getDiasRestantes).toList());
        assertEquals(List.of(NivelAlerta.VENCIDA, NivelAlerta.CRITICA, NivelAlerta.NORMAL),
                lista.stream().map(LicenciaDTO::getNivelAlerta).toList());
    }

    @Test
    void validaElRangoDeDiasDeLaConsultaDeVencimientos() {
        assertThrows(NegocioException.class, () -> facade.listarVencimientos(-1));
        assertThrows(NegocioException.class, () -> facade.listarVencimientos(366));
    }

    @Test
    void soloUnAdministradorPuedeAnular() {
        assertThrows(NegocioException.class, () -> facade.anular(5, usuario(Rol.VENDEDOR)));
        verify(licencias, never()).buscarPorId(any());
    }

    @Test
    void elAdministradorAnulaUnaLicenciaVigente() {
        Licencia l = Licencia.anual(cliente, producto, HOY);
        when(licencias.buscarPorId(5)).thenReturn(Optional.of(l));

        facade.anular(5, usuario(Rol.ADMINISTRADOR));

        assertEquals(EstadoLicencia.ANULADA, l.getEstado());
    }

    @Test
    void anularUnaLicenciaYaAnuladaDaUnMensajeClaro() {
        Licencia l = Licencia.anual(cliente, producto, HOY);
        l.anular();
        when(licencias.buscarPorId(5)).thenReturn(Optional.of(l));

        NegocioException ex = assertThrows(NegocioException.class,
                () -> facade.anular(5, usuario(Rol.ADMINISTRADOR)));
        assertTrue(ex.getMessage().contains("vigente"));
    }

    @Test
    void actualizaLasVencidasConLaFechaDeHoy() {
        when(licencias.marcarVencidas(HOY)).thenReturn(2);
        assertEquals(2, facade.actualizarVencidas());
    }

    private static LicenciaDTO dto(LocalDate fin, EstadoLicencia estado) {
        return new LicenciaDTO(1, "20512345671", "Perez SAC", "Marco", "AutoSire",
                fin.minusYears(1), fin, new BigDecimal("1200.00"), estado);
    }
}
