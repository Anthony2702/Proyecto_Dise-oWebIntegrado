package pe.utp.autodev.seguridad;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Agrega cabeceras de seguridad a todas las respuestas:
 * - X-Frame-Options: DENY -> ninguna otra pagina puede mostrar el portal dentro de un marco
 *   (evita el "clickjacking").
 * - X-Content-Type-Options: nosniff -> el navegador respeta el tipo de archivo que envia el servidor.
 * - Referrer-Policy: same-origin -> no se envia la direccion del portal a otros sitios.
 */
@WebFilter("/*")
public class FiltroCabeceras extends HttpFilter {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("Referrer-Policy", "same-origin");
        chain.doFilter(req, res);
    }
}
