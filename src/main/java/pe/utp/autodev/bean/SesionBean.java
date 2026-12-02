package pe.utp.autodev.bean;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.seguridad.FiltroAutenticacion;

/** Datos del usuario que inicio sesion y cierre de sesion (RF03). */
@Named
@SessionScoped
public class SesionBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(SesionBean.class);

    private UsuarioSesionDTO usuario;

    /**
     * Guarda el usuario autenticado en la sesion.
     *
     * @param usuario datos del usuario sin la clave
     */
    void iniciar(UsuarioSesionDTO usuario) {
        this.usuario = usuario;
        FacesContext.getCurrentInstance().getExternalContext().getSessionMap()
                .put(FiltroAutenticacion.ATRIBUTO_USUARIO, usuario);
    }

    /**
     * Cierra la sesion (RF03).
     *
     * @return resultado de navegacion hacia la pantalla de acceso
     */
    public String salir() {
        ExternalContext ext = FacesContext.getCurrentInstance().getExternalContext();
        if (usuario != null) {
            LOG.info("Cierre de sesion: {}", usuario.getCorreo());
        }
        ext.invalidateSession();
        return "login";
    }

    public UsuarioSesionDTO getUsuario() {
        return usuario;
    }

    public boolean isAutenticado() {
        return usuario != null;
    }

    public boolean isAdministrador() {
        return usuario != null && usuario.isAdministrador();
    }
}
