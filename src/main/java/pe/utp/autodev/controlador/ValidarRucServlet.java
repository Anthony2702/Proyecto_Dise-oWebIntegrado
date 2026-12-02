package pe.utp.autodev.controlador;

import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import pe.utp.autodev.fachada.ClienteFacade;

/**
 * Servlet que responde a una peticion Ajax (jQuery) para validar el RUC mientras el
 * usuario llena el formulario de clientes.
 *
 * GET /app/validar-ruc?ruc=20512345678
 * Respuesta JSON: {"disponible": true, "mensaje": "RUC disponible."}
 */
@WebServlet("/app/validar-ruc")
public class ValidarRucServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Jsonb JSON = JsonbBuilder.create();

    @Inject
    private ClienteFacade clienteFacade;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String ruc = req.getParameter("ruc") == null ? "" : req.getParameter("ruc").trim();
        String error = clienteFacade.revisarRuc(ruc);

        Map<String, Object> respuesta = Map.of(
                "disponible", error == null,
                "mensaje", error == null ? "RUC disponible." : error);

        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write(JSON.toJson(respuesta));
    }
}
