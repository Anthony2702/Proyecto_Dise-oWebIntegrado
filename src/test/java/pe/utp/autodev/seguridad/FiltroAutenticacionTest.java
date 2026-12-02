package pe.utp.autodev.seguridad;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.Rol;

/** Pruebas de seguridad del filtro: control de acceso (RF02) y proteccion CSRF de la API. */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FiltroAutenticacionTest {

    @Mock private HttpServletRequest peticion;
    @Mock private HttpServletResponse respuesta;
    @Mock private HttpSession sesion;
    @Mock private FilterChain cadena;

    private final FiltroAutenticacion filtro = new FiltroAutenticacion();
    private final StringWriter cuerpo = new StringWriter();

    @BeforeEach
    void preparar() throws Exception {
        when(peticion.getContextPath()).thenReturn("/autodev-portal");
        when(respuesta.getWriter()).thenReturn(new PrintWriter(cuerpo));
    }

    private void conSesion() {
        when(peticion.getSession(false)).thenReturn(sesion);
        when(sesion.getAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO))
                .thenReturn(new UsuarioSesionDTO(1, "Admin", "admin@autodev.pe", Rol.ADMINISTRADOR));
    }

    private void peticionA(String metodo, String ruta) {
        when(peticion.getMethod()).thenReturn(metodo);
        when(peticion.getRequestURI()).thenReturn("/autodev-portal" + ruta);
    }

    @Test
    void sinSesionUnaPaginaInternaVaAlLogin() throws Exception {
        peticionA("GET", "/app/panel.xhtml");

        filtro.doFilter(peticion, respuesta, cadena);

        verify(respuesta).sendRedirect("/autodev-portal/login.xhtml");
        verify(cadena, never()).doFilter(peticion, respuesta);
    }

    @Test
    void sinSesionLaApiResponde401() throws Exception {
        peticionA("GET", "/api/clientes");

        filtro.doFilter(peticion, respuesta, cadena);

        verify(respuesta).setStatus(401);
        assertTrue(cuerpo.toString().contains("Debe iniciar sesión"));
    }

    @Test
    void conSesionUnPostALaApiSinCabeceraAjaxSeRechaza() throws Exception {
        conSesion();
        peticionA("POST", "/api/clientes");

        filtro.doFilter(peticion, respuesta, cadena);

        verify(respuesta).setStatus(403);
        verify(cadena, never()).doFilter(peticion, respuesta);
    }

    @Test
    void conSesionUnPostALaApiDesdeJqueryPasa() throws Exception {
        conSesion();
        peticionA("POST", "/api/clientes");
        when(peticion.getHeader("X-Requested-With")).thenReturn("XMLHttpRequest");

        filtro.doFilter(peticion, respuesta, cadena);

        verify(cadena).doFilter(peticion, respuesta);
    }

    @Test
    void conSesionUnGetALaApiPasaSinCabecera() throws Exception {
        conSesion();
        peticionA("GET", "/api/clientes");

        filtro.doFilter(peticion, respuesta, cadena);

        verify(cadena).doFilter(peticion, respuesta);
    }
}
