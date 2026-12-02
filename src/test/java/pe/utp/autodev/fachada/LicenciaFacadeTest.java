package pe.utp.autodev.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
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

/** Pruebas unitarias de LicenciaFacade (TDD) con DAO simulados por Mockito. */
@ExtendWith(MockitoExtension.class)
class LicenciaFacadeTest {

    private static final LocalDate HOY = LocalDate.now();

    @Mock private LicenciaDAO licenciaDAO;
    @Mock private ClienteDAO clienteDAO;
    @Mock private ProductoDAO productoDAO;

    @InjectMocks
    private LicenciaFacade facade;

    private Cliente cliente;
    private Producto producto;

    @BeforeEach
    void preparar() {
        cliente = new Cliente();
        cliente.setId(1);
        producto = new Producto();
        producto.setId(2);
        producto.setNombre("AutoGuias");
        producto.setPrecioAnual(new BigDecimal("950.00"));
    }

    private static UsuarioSesionDTO usuario(Rol rol) {
        return new UsuarioSesionDTO(1, "Prueba", "prueba@autodev.pe", rol);
    }

    @Test
    void asignaUnaLicenciaDeUnAnioConElPrecioDelProducto() {
        when(clienteDAO.buscarPorId(1)).thenReturn(Optional.of(cliente));
        when(productoDAO.buscarPorId(2)).thenReturn(Optional.of(producto));
        when(licenciaDAO.guardar(any())).thenAnswer(inv -> inv.getArgument(0));

        facade.asignar(1, 2, HOY);

        ArgumentCaptor<Licencia> guardada = ArgumentCaptor.forClass(Licencia.class);
        verify(licenciaDAO).guardar(guardada.capture());
        assertEquals(HOY.plusYears(1), guardada.getValue().getFechaFin());
        assertEquals(new BigDecimal("950.00"), guardada.getValue().getMontoContrato());
    }

    @Test
    void noAsignaSiElClienteYaTieneEseProductoVigente() {
        when(clienteDAO.buscarPorId(1)).thenReturn(Optional.of(cliente));
        when(productoDAO.buscarPorId(2)).thenReturn(Optional.of(producto));
        when(licenciaDAO.existeVigente(1, 2)).thenReturn(true);

        NegocioException ex = assertThrows(NegocioException.class, () -> facade.asignar(1, 2, HOY));

        assertTrue(ex.getMessage().contains("ya tiene"));
        verify(licenciaDAO, never()).guardar(any());
    }

    @Test
    void noAsignaAUnClienteInactivo() {
        cliente.setEstado(EstadoRegistro.INACTIVO);
        when(clienteDAO.buscarPorId(1)).thenReturn(Optional.of(cliente));

        assertThrows(NegocioException.class, () -> facade.asignar(1, 2, HOY));
    }

    @Test
    void exigeClienteProductoYFechaDentroDeUnAnio() {
        assertThrows(NegocioException.class, () -> facade.asignar(null, 2, HOY));
        assertThrows(NegocioException.class, () -> facade.asignar(1, 2, null));
        assertThrows(NegocioException.class, () -> facade.asignar(1, 2, HOY.minusYears(2)));
    }

    @Test
    void clasificaLosVencimientosPorColor() {
        when(licenciaDAO.listarQueVencenHasta(HOY.plusDays(60))).thenReturn(List.of(
                licencia(HOY.minusDays(3), EstadoLicencia.VENCIDA),
                licencia(HOY.plusDays(10), EstadoLicencia.VIGENTE),
                licencia(HOY.plusDays(45), EstadoLicencia.VIGENTE)));

        List<LicenciaDTO> lista = facade.listarVencimientos(60);

        assertEquals(List.of(NivelAlerta.VENCIDA, NivelAlerta.CRITICA, NivelAlerta.NORMAL),
                lista.stream().map(LicenciaDTO::getNivelAlerta).toList());
    }

    @Test
    void losDiasDeLaConsultaDebenEstarEntre0Y365() {
        assertThrows(NegocioException.class, () -> facade.listarVencimientos(-1));
        assertThrows(NegocioException.class, () -> facade.listarVencimientos(366));
    }

    @Test
    void unVendedorNoPuedeAnular() {
        assertThrows(NegocioException.class, () -> facade.anular(5, usuario(Rol.VENDEDOR)));
        verify(licenciaDAO, never()).actualizar(any());
    }

    @Test
    void elAdministradorAnulaUnaLicenciaVigente() {
        Licencia l = Licencia.anual(cliente, producto, HOY);
        when(licenciaDAO.buscarPorId(5)).thenReturn(Optional.of(l));

        facade.anular(5, usuario(Rol.ADMINISTRADOR));

        assertEquals(EstadoLicencia.ANULADA, l.getEstado());
        verify(licenciaDAO).actualizar(l);
    }

    @Test
    void exportaLosVencimientosAExcelConUnaFilaPorLicencia() throws Exception {
        when(licenciaDAO.listarQueVencenHasta(HOY.plusDays(30))).thenReturn(List.of(
                licencia(HOY.minusDays(3), EstadoLicencia.VENCIDA),
                licencia(HOY.plusDays(10), EstadoLicencia.VIGENTE)));

        byte[] excel = facade.exportarVencimientos(30);

        try (var libro = new org.apache.poi.xssf.usermodel.XSSFWorkbook(new java.io.ByteArrayInputStream(excel))) {
            var hoja = libro.getSheetAt(0);
            assertEquals(5, hoja.getLastRowNum());
            assertEquals("20512345678", hoja.getRow(4).getCell(1).getStringCellValue());
            assertEquals("VENCIDA", hoja.getRow(4).getCell(10).getStringCellValue());
        }
    }

    private static LicenciaDTO licencia(LocalDate fin, EstadoLicencia estado) {
        return new LicenciaDTO(1, "20512345678", "Perez SAC", "Marco", "AutoSire",
                fin.minusYears(1), fin, new BigDecimal("1200.00"), estado);
    }
}
