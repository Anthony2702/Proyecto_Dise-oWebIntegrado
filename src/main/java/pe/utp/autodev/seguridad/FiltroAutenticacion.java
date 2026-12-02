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
 * Impide el acceso a las paginas internas ({@code /app/*}) sin una sesion activa (RF02).
 *
 * <p>Si la peticion es Ajax de JSF responde con una redireccion parcial para que el
 * navegador vaya a la pantalla de acceso. Ademas evita que el navegador guarde en cache
 * las paginas internas, asi el boton Atras no muestra datos despues de cerrar sesion.</p>
 */
@WebFilter(urlPatterns = "/app/*")
public class FiltroAutenticacion extends HttpFilter {

    private static final long serialVersionUID = 1L;

    /** Nombre del atributo de sesion con el usuario autenticado. */
    public static final String ATRIBUTO_USUARIO = "usuarioSesion";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpSession sesion = req.getSession(false);
        boolean autenticado = sesion != null && sesion.getAttribute(ATRIBUTO_USUARIO) != null;

        if (!autenticado) {
            String login = req.getContextPath() + "/login.xhtml";
            if ("partial/ajax".equals(req.getHeader("Faces-Request"))) {
                res.setContentType("text/xml");
                res.setCharacterEncoding("UTF-8");
                res.getWriter().printf(
                        "<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response><redirect url=\"%s\"/></partial-response>",
                        login);
            } else {
                res.sendRedirect(login);
            }
            return;
        }

        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);
        chain.doFilter(req, res);
    }
}
