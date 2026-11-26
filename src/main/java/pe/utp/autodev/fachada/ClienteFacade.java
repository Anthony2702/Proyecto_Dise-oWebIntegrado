package pe.utp.autodev.fachada;

import com.google.common.base.Preconditions;
import jakarta.persistence.PersistenceException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import org.apache.commons.validator.routines.EmailValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.persistencia.UnidadDeTrabajo;
import pe.utp.autodev.util.Textos;
import pe.utp.autodev.util.ValidadorRuc;

/**
 * Casos de uso de la cartera de clientes (patron Facade).
 * Concentra las reglas de RF05, RF06, RF07 y RF15 y oculta a las vistas los DAO y las transacciones.
 */
public class ClienteFacade {

    private static final Logger LOG = LoggerFactory.getLogger(ClienteFacade.class);
    private static final Pattern TELEFONO = Pattern.compile("\\+?[0-9]{7,15}");

    private final ClienteDAO clientes;
    private final UnidadDeTrabajo uow;
    private final Clock reloj;

    /**
     * @param clientes acceso a datos de clientes
     * @param uow unidad de trabajo para las transacciones
     * @param reloj reloj para la fecha de registro
     */
    public ClienteFacade(ClienteDAO clientes, UnidadDeTrabajo uow, Clock reloj) {
        this.clientes = Preconditions.checkNotNull(clientes);
        this.uow = Preconditions.checkNotNull(uow);
        this.reloj = Preconditions.checkNotNull(reloj);
    }

    /**
     * Registra un cliente nuevo (RF05 y RF06).
     *
     * @param datos datos ingresados
     * @return cliente registrado con su id
     * @throws NegocioException si algun dato no es valido o el RUC ya existe
     */
    public ClienteDTO registrar(ClienteDTO datos) {
        String ruc = datos.getRuc() == null ? null : datos.getRuc().trim();
        if (!ValidadorRuc.esValido(ruc)) {
            throw new NegocioException("El RUC debe tener 11 digitos, empezar con 10, 15, 16, 17 o 20 "
                    + "y tener un digito verificador valido.");
        }
        Cliente c = new Cliente();
        c.setRuc(ruc);
        copiarDatosEditables(datos, c);
        c.setFechaRegistro(LocalDate.now(reloj));
        c.setEstado(EstadoRegistro.ACTIVO);

        try {
            Cliente guardado = uow.ejecutar(() -> {
                if (clientes.existeRuc(ruc)) {
                    throw new NegocioException("El RUC " + ruc + " ya esta registrado.");
                }
                return clientes.guardar(c);
            });
            LOG.info("Cliente registrado: id={} ruc={}", guardado.getId(), ruc);
            return ClienteDTO.desde(guardado);
        } catch (PersistenceException ex) {
            LOG.warn("No se pudo registrar el cliente con RUC {}", ruc, ex);
            throw new NegocioException("No se pudo registrar el cliente. Verifique que el RUC no este duplicado.", ex);
        }
    }

    /**
     * Actualiza razon social, contacto, correo y telefono (RF15). El RUC no se puede cambiar.
     *
     * @param datos datos con el id del cliente
     * @return cliente actualizado
     * @throws NegocioException si el cliente no existe o los datos no son validos
     */
    public ClienteDTO actualizar(ClienteDTO datos) {
        Cliente editado = new Cliente();
        copiarDatosEditables(datos, editado);
        ClienteDTO resultado = uow.ejecutar(() -> {
            Cliente c = clientes.buscarPorId(datos.getId())
                    .orElseThrow(() -> new NegocioException("El cliente no existe."));
            c.setRazonSocial(editado.getRazonSocial());
            c.setContacto(editado.getContacto());
            c.setCorreo(editado.getCorreo());
            c.setTelefono(editado.getTelefono());
            return ClienteDTO.desde(c);
        });
        LOG.info("Cliente actualizado: id={}", datos.getId());
        return resultado;
    }

    /** @return todos los clientes ordenados por id (RF07) */
    public List<ClienteDTO> listar() {
        return uow.consultar(() -> clientes.listarTodos().stream()
                .sorted(Comparator.comparing(Cliente::getId))
                .map(ClienteDTO::desde)
                .toList());
    }

    /** @return clientes activos por razon social, para elegir al asignar licencias */
    public List<ClienteDTO> listarActivos() {
        return uow.consultar(() -> clientes.listarActivos().stream().map(ClienteDTO::desde).toList());
    }

    /**
     * @param id identificador
     * @return el cliente
     * @throws NegocioException si no existe
     */
    public ClienteDTO buscar(Integer id) {
        return uow.consultar(() -> clientes.buscarPorId(id).map(ClienteDTO::desde)
                .orElseThrow(() -> new NegocioException("El cliente no existe.")));
    }

    /** Valida y copia los datos que se pueden editar. */
    private static void copiarDatosEditables(ClienteDTO datos, Cliente destino) {
        String razonSocial = Textos.normalizar(datos.getRazonSocial());
        String contacto = Textos.normalizar(datos.getContacto());
        String correo = datos.getCorreo() == null ? null : datos.getCorreo().trim().toLowerCase();
        String telefono = Textos.normalizar(datos.getTelefono());

        if (razonSocial == null || razonSocial.length() > 150) {
            throw new NegocioException("La razon social es obligatoria (maximo 150 caracteres).");
        }
        if (contacto == null || contacto.length() > 80) {
            throw new NegocioException("El nombre de contacto es obligatorio (maximo 80 caracteres).");
        }
        if (correo == null || correo.length() > 100 || !EmailValidator.getInstance().isValid(correo)) {
            throw new NegocioException("Ingrese un correo electronico valido.");
        }
        if (telefono != null) {
            telefono = telefono.replace(" ", "");
            if (!TELEFONO.matcher(telefono).matches()) {
                throw new NegocioException("El telefono debe tener entre 7 y 15 digitos.");
            }
        }
        destino.setRazonSocial(razonSocial);
        destino.setContacto(contacto);
        destino.setCorreo(correo);
        destino.setTelefono(telefono);
    }
}
