package pe.utp.autodev.fachada;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.config.ConfiguracionApp;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dao.ProductoDAO;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.dto.ProductoDTO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Licencia;
import pe.utp.autodev.entidad.Producto;
import pe.utp.autodev.excepcion.NegocioException;

/**
 * Fachada de licencias (patron Facade): asignar, listar, ver vencimientos y anular.
 * Cubre RF08 a RF13, RF16 (anular) y RF18 (marcar vencidas).
 */
@ApplicationScoped
public class LicenciaFacade {

    private static final Logger LOG = LoggerFactory.getLogger(LicenciaFacade.class);

    @Inject
    private LicenciaDAO licenciaDAO;

    @Inject
    private ClienteDAO clienteDAO;

    @Inject
    private ProductoDAO productoDAO;

    /** Dias para considerar una licencia "critica" (por vencer). Viene de autodev.properties. */
    private final int diasCriticos =
            ConfiguracionApp.getInstancia().obtenerEntero("autodev.vencimiento.dias-criticos", 30);

    /**
     * Asigna una licencia anual (RF08, RF09 y RF10).
     *
     * @param idCliente cliente activo
     * @param idProducto producto activo
     * @param inicio fecha de inicio
     * @return licencia registrada
     * @throws NegocioException si falta un dato o el cliente ya tiene ese producto vigente
     */
    public LicenciaDTO asignar(Integer idCliente, Integer idProducto, LocalDate inicio) {
        if (idCliente == null || idProducto == null || inicio == null) {
            throw new NegocioException("Seleccione cliente, producto y fecha de inicio.");
        }
        LocalDate hoy = LocalDate.now();
        if (inicio.isBefore(hoy.minusYears(1)) || inicio.isAfter(hoy.plusYears(1))) {
            throw new NegocioException("La fecha de inicio debe estar dentro de un año antes o después de hoy.");
        }
        Cliente cliente = clienteDAO.buscarPorId(idCliente)
                .filter(c -> c.getEstado() == EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new NegocioException("El cliente no existe o está inactivo."));
        Producto producto = productoDAO.buscarPorId(idProducto)
                .filter(p -> p.getEstado() == EstadoRegistro.ACTIVO)
                .orElseThrow(() -> new NegocioException("El producto no existe o está inactivo."));
        if (licenciaDAO.existeVigente(idCliente, idProducto)) {
            throw new NegocioException("El cliente ya tiene una licencia vigente de " + producto.getNombre() + ".");
        }

        // La entidad calcula la fecha de fin (+1 anio) y toma el precio del producto
        Licencia nueva = licenciaDAO.guardar(Licencia.anual(cliente, producto, inicio));
        LOG.info("Licencia {} asignada al cliente {} hasta {}", nueva.getId(), idCliente, nueva.getFechaFin());

        return new LicenciaDTO(nueva.getId(), cliente.getRuc(), cliente.getRazonSocial(), cliente.getContacto(),
                producto.getNombre(), nueva.getFechaInicio(), nueva.getFechaFin(), nueva.getMontoContrato(),
                nueva.getEstado()).evaluar(hoy, diasCriticos);
    }

    /** @return todas las licencias con sus dias restantes y su nivel de alerta (RF11) */
    public List<LicenciaDTO> listar() {
        LocalDate hoy = LocalDate.now();
        return licenciaDAO.listarDetalle().stream().map(l -> l.evaluar(hoy, diasCriticos)).toList();
    }

    /**
     * Licencias vencidas y las que vencen dentro de los proximos dias (RF12 y RF13).
     *
     * @param dias cuantos dias hacia adelante (de 0 a 365)
     * @return licencias ordenadas por fecha de fin
     * @throws NegocioException si los dias estan fuera de rango
     */
    public List<LicenciaDTO> listarVencimientos(int dias) {
        if (dias < 0 || dias > 365) {
            throw new NegocioException("Los días deben estar entre 0 y 365.");
        }
        LocalDate hoy = LocalDate.now();
        return licenciaDAO.listarQueVencenHasta(hoy.plusDays(dias)).stream()
                .map(l -> l.evaluar(hoy, diasCriticos))
                .toList();
    }

    /** @return productos activos (para el combo al asignar licencias) */
    public List<ProductoDTO> listarProductos() {
        return productoDAO.listarActivos().stream().map(ProductoDTO::desde).toList();
    }

    /**
     * Anula una licencia vigente (RF16). Solo puede hacerlo un administrador.
     *
     * @param idLicencia licencia a anular
     * @param usuario usuario que lo pide
     * @throws NegocioException si no es administrador o la licencia no esta vigente
     */
    public void anular(Integer idLicencia, UsuarioSesionDTO usuario) {
        if (usuario == null || !usuario.isAdministrador()) {
            throw new NegocioException("Solo un administrador puede anular licencias.");
        }
        Licencia l = licenciaDAO.buscarPorId(idLicencia)
                .orElseThrow(() -> new NegocioException("La licencia no existe."));
        try {
            l.anular();
        } catch (IllegalStateException ex) {
            throw new NegocioException("Solo se puede anular una licencia vigente.");
        }
        licenciaDAO.actualizar(l);
        LOG.info("Licencia {} anulada por {}", idLicencia, usuario.getCorreo());
    }

    /**
     * Cambia a VENCIDA las licencias vigentes cuya fecha de fin ya paso (RF18).
     *
     * @return cuantas licencias cambiaron
     */
    public int actualizarVencidas() {
        return licenciaDAO.marcarVencidas(LocalDate.now());
    }

    /** @return dias configurados para considerar una licencia critica */
    public int getDiasCriticos() {
        return diasCriticos;
    }
}
