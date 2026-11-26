package pe.utp.autodev.controlador;

import java.io.IOException;
import java.util.Optional;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import pe.utp.autodev.dao.jpa.UsuarioJpaDAO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.fachada.AutenticacionFacade;
import pe.utp.autodev.modelo.Usuario;
import pe.utp.autodev.persistencia.FabricaEntityManager;
import pe.utp.autodev.persistencia.UnidadDeTrabajoJpa;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private AutenticacionFacade autenticacion;

    @Override
    public void init() {
        autenticacion = new AutenticacionFacade(new UsuarioJpaDAO(),
                new UnidadDeTrabajoJpa(FabricaEntityManager.obtener()));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String correo = request.getParameter("txtCorreo");
        String clave = request.getParameter("txtClave");

        Optional<UsuarioSesionDTO> sesionUsuario = autenticacion.autenticar(correo, clave);
        if (sesionUsuario.isEmpty()) {
            request.setAttribute("mensaje", "Correo o clave incorrectos.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        UsuarioSesionDTO datos = sesionUsuario.get();
        Usuario u = new Usuario();
        u.setIdUsuario(datos.getId());
        u.setNombres(datos.getNombres());
        u.setCorreo(datos.getCorreo());
        u.setRol(datos.getRol().name());

        // Nueva sesion despues de autenticar para evitar la fijacion de sesion
        HttpSession anterior = request.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession sesion = request.getSession(true);
        sesion.setAttribute("usuario", u);
        response.sendRedirect("DashboardServlet");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("login.jsp");
    }
}
