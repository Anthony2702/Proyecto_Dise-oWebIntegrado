package pe.utp.autodev.controlador;

import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import pe.utp.autodev.dao.DiagnosticoDAO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.seguridad.FiltroAutenticacion;

/**
 * Controlador (MVC) de la pagina de diagnostico, solo para el administrador.
 * El servlet pide los datos al DAO y se los pasa a la vista JSP, que solo los muestra:
 * asi la JSP no tiene ninguna consulta SQL.
 *
 * GET /app/diagnostico
 */
@WebServlet("/app/diagnostico")
public class DiagnosticoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Inject
    private DiagnosticoDAO diagnosticoDAO;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        // 1. Solo el administrador puede ver esta pagina
        UsuarioSesionDTO usuario = (UsuarioSesionDTO) req.getSession().getAttribute(FiltroAutenticacion.ATRIBUTO_USUARIO);
        if (usuario == null || !usuario.isAdministrador()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        // 2. El modelo: datos que se van a mostrar
        req.setAttribute("versionMysql", diagnosticoDAO.obtenerVersionBaseDatos());
        req.setAttribute("versionJava", System.getProperty("java.version"));
        req.setAttribute("usuario", usuario);
        // 3. La vista: la JSP esta en WEB-INF para que nadie la abra sin pasar por aqui
        req.getRequestDispatcher("/WEB-INF/vistas/diagnostico.jsp").forward(req, res);
    }
}
