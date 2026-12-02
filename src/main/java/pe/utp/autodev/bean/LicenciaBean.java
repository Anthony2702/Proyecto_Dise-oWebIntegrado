package pe.utp.autodev.bean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.dto.ProductoDTO;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.fachada.ClienteFacade;
import pe.utp.autodev.fachada.LicenciaFacade;

/** Managed Bean de la pantalla licencias.xhtml: asignar, listar, anular y exportar (RF08 a RF11, RF16 y RF17). */
@Named
@ViewScoped
public class LicenciaBean implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(LicenciaBean.class);

    @Inject
    private LicenciaFacade licenciaFacade;

    @Inject
    private ClienteFacade clienteFacade;

    @Inject
    private SesionBean sesion;

    private List<LicenciaDTO> lista;
    private List<ClienteDTO> clientes;
    private List<ProductoDTO> productos;

    // Campos del formulario
    private Integer idCliente;
    private Integer idProducto;
    private LocalDate fechaInicio = LocalDate.now();

    /** Carga la tabla y los combos al abrir la pantalla. */
    @PostConstruct
    public void cargar() {
        lista = licenciaFacade.listar();
        clientes = clienteFacade.listarActivos();
        productos = licenciaFacade.listarProductos();
    }

    /** Boton "Registrar": asigna la licencia anual. */
    public void asignar() {
        try {
            LicenciaDTO nueva = licenciaFacade.asignar(idCliente, idProducto, fechaInicio);
            Mensajes.exito("Licencia registrada con vigencia hasta el " + nueva.getFechaFin() + ".");
            idCliente = null;
            idProducto = null;
            fechaInicio = LocalDate.now();
            lista = licenciaFacade.listar();
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        } catch (RuntimeException ex) {
            LOG.error("Error al asignar licencia", ex);
            Mensajes.errorInesperado();
        }
    }

    /**
     * Boton "Anular" de la tabla (solo lo ve el administrador).
     *
     * @param id licencia a anular
     */
    public void anular(Integer id) {
        try {
            licenciaFacade.anular(id, sesion.getUsuario());
            Mensajes.exito("Licencia anulada.");
            lista = licenciaFacade.listar();
        } catch (NegocioException ex) {
            Mensajes.error(ex.getMessage());
        } catch (RuntimeException ex) {
            LOG.error("Error al anular licencia", ex);
            Mensajes.errorInesperado();
        }
    }

    /** Boton "Exportar a Excel": descarga todas las licencias (RF17). */
    public void exportar() {
        Descarga.excel(licenciaFacade.exportarLicencias(), "licencias_" + LocalDate.now() + ".xlsx");
    }

    public List<LicenciaDTO> getLista() { return lista; }
    public List<ClienteDTO> getClientes() { return clientes; }
    public List<ProductoDTO> getProductos() { return productos; }

    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public Integer getIdProducto() { return idProducto; }
    public void setIdProducto(Integer idProducto) { this.idProducto = idProducto; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
}
