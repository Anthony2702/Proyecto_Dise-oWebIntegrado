package pe.utp.autodev.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtro de seguridad (RF02): nadie entra a las paginas internas (/app/*) ni a la
 * API REST (/api/*) sin haber iniciado sesion.
 *
 * - Pagina normal sin sesion: redirige al login.
 * - Peticion Ajax de JSF sin sesion: le dice al navegador que vaya al login.
 * - API REST sin sesion: responde 401 con un mensaje en JSON.
 * - Proteccion CSRF: en la API, los POST y PUT deben traer la cabecera
 *   X-Requested-With: XMLHttpRequest (jQuery la pone sola). Otra pagina web no puede
 *   enviar esa cabecera, asi que no puede hacer cambios usando la sesion del usuario.
 * Ademas pide al navegador no guardar copia de las paginas internas, para que el boton
 * "Atras" no muestre datos despues de cerrar sesion.
 */
@WebFilter(urlPatterns = {"/app/*", "/api/*"})
public class FiltroAutenticacion extends HttpFilter {

    private static final long serialVersionUID = 1L;

    /** Nombre del atributo de sesion donde se guarda el usuario que ingreso. */
    public static final String ATRIBUTO_USUARIO = "usuarioSesion";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpSession sesion = req.getSession(false);
        boolean autenticado = sesion != null && sesion.getAttribute(ATRIBUTO_USUARIO) != null;

        if (!autenticado) {
            String login = req.getContextPath() + "/login.xhtml";
            String ruta = req.getRequestURI().substring(req.getContextPath().length());
            res.setCharacterEncoding("UTF-8");
            if (ruta.startsWith("/api/")) {
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.setContentType("application/problem+json");
                res.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Unauthorized\","
                        + "\"status\":401,\"detail\":\"Debe iniciar sesión.\"}");
            } else if ("partial/ajax".equals(req.getHeader("Faces-Request"))) {
                res.setContentType("text/xml");
                res.getWriter().printf("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<partial-response><redirect url=\"%s\"/></partial-response>", login);
            } else {
                res.sendRedirect(login);
            }
            return;
        }

        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        boolean cambiaDatos = !"GET".equals(req.getMethod());
        if (ruta.startsWith("/api/") && cambiaDatos
                && !"XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            res.setContentType("application/problem+json");
            res.setCharacterEncoding("UTF-8");
            res.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Forbidden\","
                    + "\"status\":403,\"detail\":\"Solicitud rechazada.\"}");
            return;
        }

        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        chain.doFilter(req, res);
    }
}
