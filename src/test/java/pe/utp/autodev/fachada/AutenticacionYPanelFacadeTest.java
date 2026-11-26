package pe.utp.autodev.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dao.PagoDAO;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.dto.IndicadoresDTO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Rol;
import pe.utp.autodev.entidad.Usuario;
import pe.utp.autodev.persistencia.UnidadDeTrabajoDirecta;
import pe.utp.autodev.util.Claves;

@ExtendWith(MockitoExtension.class)
class AutenticacionYPanelFacadeTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 26);
    private static final Clock RELOJ = Clock.fixed(
            HOY.atStartOfDay(ZoneId.of("America/Lima")).toInstant(), ZoneId.of("America/Lima"));

    @Mock private UsuarioDAO usuarios;
    @Mock private ClienteDAO clientes;
    @Mock private LicenciaDAO licencias;
    @Mock private PagoDAO pagos;

    private Usuario usuario(String clave, EstadoRegistro estado) {
        Usuario u = new Usuario();
        u.setId(1);
        u.setNombres("Anthony Flores");
        u.setCorreo("admin@autodev.pe");
        u.setClave(Claves.resumir(clave));
        u.setRol(Rol.ADMINISTRADOR);
        u.setEstado(estado);
        return u;
    }

    @Test
    void autenticaConLaClaveCorrectaYNoDevuelveLaClave() {
        when(usuarios.buscarPorCorreo("admin@autodev.pe")).thenReturn(Optional.of(usuario("admin123", EstadoRegistro.ACTIVO)));
        AutenticacionFacade facade = new AutenticacionFacade(usuarios, new UnidadDeTrabajoDirecta());

        Optional<UsuarioSesionDTO> sesion = facade.autenticar(" admin@autodev.pe ", "admin123");

        assertTrue(sesion.isPresent());
        assertEquals(Rol.ADMINISTRADOR, sesion.get().getRol());
        assertTrue(sesion.get().isAdministrador());
    }

    @Test
    void rechazaClaveIncorrectaUsuarioInactivoYCorreoInexistente() {
        AutenticacionFacade facade = new AutenticacionFacade(usuarios, new UnidadDeTrabajoDirecta());

        when(usuarios.buscarPorCorreo("admin@autodev.pe")).thenReturn(Optional.of(usuario("admin123", EstadoRegistro.ACTIVO)));
        assertFalse(facade.autenticar("admin@autodev.pe", "otra").isPresent());

        when(usuarios.buscarPorCorreo("admin@autodev.pe")).thenReturn(Optional.of(usuario("admin123", EstadoRegistro.INACTIVO)));
        assertFalse(facade.autenticar("admin@autodev.pe", "admin123").isPresent());

        when(usuarios.buscarPorCorreo(anyString())).thenReturn(Optional.empty());
        assertFalse(facade.autenticar("nadie@autodev.pe", "admin123").isPresent());
    }

    @Test
    void rechazaDatosVacios() {
        AutenticacionFacade facade = new AutenticacionFacade(usuarios, new UnidadDeTrabajoDirecta());
        assertFalse(facade.autenticar("", "x").isPresent());
        assertFalse(facade.autenticar("admin@autodev.pe", null).isPresent());
    }

    @Test
    void calculaLosIndicadoresDelPanel() {
        when(clientes.contarActivos()).thenReturn(7L);
        when(licencias.contarPorEstado(EstadoLicencia.VIGENTE)).thenReturn(8L);
        when(licencias.contarVigentesQueVencenEntre(HOY, HOY.plusDays(30))).thenReturn(2L);
        when(pagos.sumarEntre(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)))
                .thenReturn(new BigDecimal("7650.00"));
        PanelFacade facade = new PanelFacade(clientes, licencias, pagos, new UnidadDeTrabajoDirecta(), RELOJ, 30);

        IndicadoresDTO ind = facade.obtenerIndicadores();

        assertEquals(7, ind.getTotalClientes());
        assertEquals(8, ind.getLicenciasVigentes());
        assertEquals(2, ind.getLicenciasPorVencer());
        assertEquals(new BigDecimal("7650.00"), ind.getRecaudadoAnio());
    }
}
