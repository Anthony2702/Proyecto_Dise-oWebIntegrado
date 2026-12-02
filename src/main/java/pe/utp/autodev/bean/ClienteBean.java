package pe.utp.autodev.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.fachada.ClienteFacade;

/**
 * Managed Bean de la pantalla clientes.xhtml: registrar, listar y editar (RF05, RF06, RF07 y RF15).
 * Es @ViewScoped: vive mientras el usuario esta en la misma pantalla.
 */
@Named
@ViewScoped
public class ClienteBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(ClienteBean.class);

    @Inject
    private ClienteFacade clienteFacade;

    private List<ClienteDTO> lista;
    private ClienteDTO nuevo = new ClienteDTO();
    private ClienteDTO enEdicion;

    /** Carga la tabla al abrir la pantalla. */
    @PostConstruct
    public void cargar() {
        lista = clienteFacade.listar();
    }

    /** Boton "Registrar": guarda el cliente y limpia el formulario. */
    public void registrar() {
        try {
            clienteFacade.registrar(nuevo);
            Mensajes.exito("Cliente registrado correctamente.");
            nuevo = new ClienteDTO();
            cargar();
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        } catch (RuntimeException ex) {
            LOG.error("Error al registrar cliente", ex);
            Mensajes.errorInesperado();
        }
    }

    /**
     * Boton "Editar" de la tabla: abre el formulario con los datos del cliente.
     *
     * @param id cliente elegido
     */
    public void editar(Integer id) {
        try {
            enEdicion = clienteFacade.buscar(id);
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        }
    }

    /** Boton "Guardar" del formulario de edicion. */
    public void guardarEdicion() {
        try {
            clienteFacade.actualizar(enEdicion);
            Mensajes.exito("Datos del cliente actualizados.");
            enEdicion = null;
            cargar();
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        } catch (RuntimeException ex) {
            LOG.error("Error al actualizar cliente", ex);
            Mensajes.errorInesperado();
        }
    }

    /** Boton "Cancelar": cierra la edicion sin guardar. */
    public void cancelarEdicion() {
        enEdicion = null;
    }

    public List<ClienteDTO> getLista() { return lista; }
    public ClienteDTO getNuevo() { return nuevo; }
    public ClienteDTO getEnEdicion() { return enEdicion; }
}
