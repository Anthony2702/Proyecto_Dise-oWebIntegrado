package pe.utp.autodev.fachada;

import com.google.common.base.Preconditions;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import pe.utp.autodev.persistencia.UnidadDeTrabajo;

/**
 * Casos de uso de licencias (patron Facade): asignacion, listados, vencimientos y anulacion.
 * Cubre RF08 a RF13, RF16 y RF18.
 */
public class LicenciaFacade {

    private static final Logger LOG = LoggerFactory.getLogger(LicenciaFacade.class);

    /** Maximo de dias que se pueden consultar hacia adelante en vencimientos. */
    public static final int MAXIMO_DIAS_CONSULTA = 365;

    private final LicenciaDAO licencias;
    private final ClienteDAO clientes;
    private final ProductoDAO productos;
    private final UnidadDeTrabajo uow;
    private final Clock reloj;
    private final int diasCriticos;

    /**
     * @param licencias acceso a datos de licencias
     * @param clientes acceso a datos de clientes
     * @param productos acceso a datos de productos
     * @param uow unidad de trabajo para las transacciones
     * @param reloj reloj para la fecha actual
     * @param diasCriticos plazo para marcar una licencia como critica
     */
    public LicenciaFacade(LicenciaDAO licencias, ClienteDAO clientes, ProductoDAO productos,
                          UnidadDeTrabajo uow, Clock reloj, int diasCriticos) {
        this.licencias = Preconditions.checkNotNull(licencias);
        this.clientes = Preconditions.checkNotNull(clientes);
        this.productos = Preconditions.checkNotNull(productos);
        this.uow = Preconditions.checkNotNull(uow);
        this.reloj = Preconditions.checkNotNull(reloj);
        Preconditions.checkArgument(diasCriticos > 0, "diasCriticos debe ser positivo");
        this.diasCriticos = diasCriticos;
    }

    /**
     * Asigna una licencia anual de un producto a un cliente (RF08, RF09 y RF10).
     *
     * @param idCliente cliente activo
     * @param idProducto producto activo
     * @param inicio fecha de inicio (hasta un anio antes o despues de hoy)
     * @return licencia registrada
     * @throws NegocioException si falta un dato, no es valido o ya existe una licencia vigente igual
     */
    public LicenciaDTO asignar(Integer idCliente, Integer idProducto, LocalDate inicio) {
        if (idCliente == null || idProducto == null || inicio == null) {
            throw new NegocioException("Seleccione cliente, producto y fecha de inicio.");
        }
        LocalDate hoy = LocalDate.now(reloj);
        if (inicio.isBefore(hoy.minusYears(1)) || inicio.isAfter(hoy.plusYears(1))) {
            throw new NegocioException("La fecha de inicio debe estar dentro de un anio antes o despues de hoy.");
        }

        Licencia guardada = uow.ejecutar(() -> {
            Cliente cliente = clientes.buscarPorId(idCliente)
                    .filter(c -> c.getEstado() == EstadoRegistro.ACTIVO)
                    .orElseThrow(() -> new NegocioException("El cliente no existe o esta inactivo."));
            Producto producto = productos.buscarPorId(idProducto)
                    .filter(p -> p.getEstado() == EstadoRegistro.ACTIVO)
                    .orElseThrow(() -> new NegocioException("El producto no existe o esta inactivo."));
            if (licencias.existeVigente(idCliente, idProducto)) {
                throw new NegocioException("El cliente ya tiene una licencia vigente de " + producto.getNombre() + ".");
            }
            return licencias.guardar(Licencia.anual(cliente, producto, inicio));
        });

        LOG.info("Licencia asignada: id={} cliente={} producto={} fin={}",
                guardada.getId(), idCliente, idProducto, guardada.getFechaFin());
        return new LicenciaDTO(guardada.getId(), guardada.getCliente().getRuc(),
                guardada.getCliente().getRazonSocial(), guardada.getCliente().getContacto(),
                guardada.getProducto().getNombre(), guardada.getFechaInicio(), guardada.getFechaFin(),
                guardada.getMontoContrato(), guardada.getEstado()).evaluar(hoy, diasCriticos);
    }

    /** @return todas las licencias con dias restantes y nivel de alerta (RF11) */
    public List<LicenciaDTO> listar() {
        LocalDate hoy = LocalDate.now(reloj);
        return uow.consultar(() -> licencias.listarDetalle().stream()
                .map(l -> l.evaluar(hoy, diasCriticos))
                .toList());
    }

    /**
     * Licencias vencidas y las que vencen dentro de los proximos dias (RF12 y RF13).
     *
     * @param dias plazo hacia adelante, de 0 a {@value #MAXIMO_DIAS_CONSULTA}
     * @return licencias ordenadas por fecha de fin con su nivel de alerta
     * @throws NegocioException si el plazo esta fuera de rango
     */
    public List<LicenciaDTO> listarVencimientos(int dias) {
        if (dias < 0 || dias > MAXIMO_DIAS_CONSULTA) {
            throw new NegocioException("Los dias deben estar entre 0 y " + MAXIMO_DIAS_CONSULTA + ".");
        }
        LocalDate hoy = LocalDate.now(reloj);
        return uow.consultar(() -> licencias.listarQueVencenHasta(hoy.plusDays(dias)).stream()
                .map(l -> l.evaluar(hoy, diasCriticos))
                .toList());
    }

    /** @return productos activos para elegir al asignar una licencia */
    public List<ProductoDTO> listarProductos() {
        return uow.consultar(() -> productos.listarActivos().stream().map(ProductoDTO::desde).toList());
    }

    /**
     * Anula una licencia vigente (RF16). Solo para administradores.
     *
     * @param idLicencia licencia a anular
     * @param usuario usuario que realiza la accion
     * @throws NegocioException si el usuario no es administrador o la licencia no esta vigente
     */
    public void anular(Integer idLicencia, UsuarioSesionDTO usuario) {
        if (usuario == null || !usuario.isAdministrador()) {
            throw new NegocioException("Solo un administrador puede anular licencias.");
        }
        uow.ejecutarSinResultado(() -> {
            Licencia l = licencias.buscarPorId(idLicencia)
                    .orElseThrow(() -> new NegocioException("La licencia no existe."));
            try {
                l.anular();
            } catch (IllegalStateException ex) {
                throw new NegocioException("Solo se puede anular una licencia vigente.");
            }
        });
        LOG.info("Licencia {} anulada por {}", idLicencia, usuario.getCorreo());
    }

    /**
     * Marca como VENCIDA las licencias vigentes cuya fecha de fin ya paso (RF18).
     *
     * @return cantidad de licencias actualizadas
     */
    public int actualizarVencidas() {
        return uow.ejecutar(() -> licencias.marcarVencidas(LocalDate.now(reloj)));
    }

    /** @return plazo configurado para considerar una licencia critica */
    public int getDiasCriticos() {
        return diasCriticos;
    }
}
