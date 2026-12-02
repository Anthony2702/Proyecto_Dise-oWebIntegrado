package pe.utp.autodev.bean;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.fachada.AutenticacionFacade;

/** Formulario de acceso al portal (RF01). La clave solo vive durante la peticion. */
@Named
@RequestScoped
public class LoginBean {

    @Inject
    private AutenticacionFacade autenticacion;

    @Inject
    private SesionBean sesion;

    private String correo;
    private String clave;

    /**
     * Si ya hay una sesion activa, va directo al panel.
     *
     * @return resultado de navegacion o null para quedarse
     */
    public String verificarSesion() {
        return sesion.isAutenticado() ? "panel" : null;
    }

    /**
     * Valida las credenciales y crea la sesion.
     *
     * @return resultado de navegacion hacia el panel, o null si las credenciales no son validas
     */
    public String ingresar() {
        Optional<UsuarioSesionDTO> usuario;
        try {
            usuario = autenticacion.autenticar(correo, clave);
        } catch (NegocioException ex) {
            // Correo bloqueado por demasiados intentos fallidos
            Mensajes.error(ex.getMessage());
            return null;
        } finally {
            clave = null;
        }
        if (usuario.isEmpty()) {
            Mensajes.error("Correo o clave incorrectos.");
            return null;
        }
        // Nuevo identificador de sesion tras autenticar (evita la fijacion de sesion)
        HttpServletRequest req = (HttpServletRequest) FacesContext.getCurrentInstance()
                .getExternalContext().getRequest();
        req.changeSessionId();
        sesion.iniciar(usuario.get());
        return "panel";
    }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
}
