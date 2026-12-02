package pe.utp.autodev.fachada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dao.PagoDAO;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.dto.IndicadoresDTO;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Rol;
import pe.utp.autodev.entidad.Usuario;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.util.Claves;

/** Pruebas del inicio de sesion (RF01) y de los indicadores del panel (RF04). */
@ExtendWith(MockitoExtension.class)
class AutenticacionYPanelFacadeTest {

    @Mock private UsuarioDAO usuarioDAO;
    @Mock private ClienteDAO clienteDAO;
    @Mock private LicenciaDAO licenciaDAO;
    @Mock private PagoDAO pagoDAO;

    @InjectMocks private AutenticacionFacade autenticacion;
    @InjectMocks private PanelFacade panel;

    private static Usuario usuario(String clave, EstadoRegistro estado) {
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
    void ingresaConLaClaveCorrecta() {
        when(usuarioDAO.buscarPorCorreo("admin@autodev.pe"))
                .thenReturn(Optional.of(usuario("admin123", EstadoRegistro.ACTIVO)));

        assertTrue(autenticacion.autenticar("admin@autodev.pe", "admin123").isPresent());
    }

    @Test
    void noIngresaConClaveIncorrectaNiSiEstaInactivo() {
        when(usuarioDAO.buscarPorCorreo("admin@autodev.pe"))
                .thenReturn(Optional.of(usuario("admin123", EstadoRegistro.ACTIVO)));
        assertFalse(autenticacion.autenticar("admin@autodev.pe", "otra").isPresent());

        when(usuarioDAO.buscarPorCorreo("admin@autodev.pe"))
                .thenReturn(Optional.of(usuario("admin123", EstadoRegistro.INACTIVO)));
        assertFalse(autenticacion.autenticar("admin@autodev.pe", "admin123").isPresent());
    }

    @Test
    void noIngresaConUnCorreoQueNoExisteNiConDatosVacios() {
        when(usuarioDAO.buscarPorCorreo(anyString())).thenReturn(Optional.empty());
        assertFalse(autenticacion.autenticar("nadie@autodev.pe", "admin123").isPresent());
        assertFalse(autenticacion.autenticar("", "admin123").isPresent());
    }

    @Test
    void despuesDeCincoIntentosFallidosBloqueaElCorreo() {
        when(usuarioDAO.buscarPorCorreo("admin@autodev.pe"))
                .thenReturn(Optional.of(usuario("admin123", EstadoRegistro.ACTIVO)));
        for (int i = 1; i <= 5; i++) {
            assertFalse(autenticacion.autenticar("admin@autodev.pe", "mala" + i).isPresent());
        }

        NegocioException ex = assertThrows(NegocioException.class,
                () -> autenticacion.autenticar("admin@autodev.pe", "admin123"));

        assertTrue(ex.getMessage().contains("Demasiados intentos"));
    }

    @Test
    void unIngresoCorrectoReiniciaLosIntentosFallidos() {
        when(usuarioDAO.buscarPorCorreo("admin@autodev.pe"))
                .thenReturn(Optional.of(usuario("admin123", EstadoRegistro.ACTIVO)));
        for (int i = 1; i <= 4; i++) {
            autenticacion.autenticar("admin@autodev.pe", "mala");
        }
        assertTrue(autenticacion.autenticar("admin@autodev.pe", "admin123").isPresent());

        for (int i = 1; i <= 4; i++) {
            autenticacion.autenticar("admin@autodev.pe", "mala");
        }
        assertTrue(autenticacion.autenticar("admin@autodev.pe", "admin123").isPresent());
    }

    @Test
    void calculaLosCuatroIndicadoresDelPanel() {
        when(clienteDAO.contarActivos()).thenReturn(7L);
        when(licenciaDAO.contarPorEstado(EstadoLicencia.VIGENTE)).thenReturn(8L);
        when(licenciaDAO.contarVigentesQueVencenEntre(any(), any())).thenReturn(2L);
        when(pagoDAO.sumarEntre(any(), any())).thenReturn(new BigDecimal("7650.00"));

        IndicadoresDTO ind = panel.obtenerIndicadores();

        assertEquals(7, ind.getTotalClientes());
        assertEquals(8, ind.getLicenciasVigentes());
        assertEquals(2, ind.getLicenciasPorVencer());
        assertEquals(new BigDecimal("7650.00"), ind.getRecaudadoAnio());
    }
}
