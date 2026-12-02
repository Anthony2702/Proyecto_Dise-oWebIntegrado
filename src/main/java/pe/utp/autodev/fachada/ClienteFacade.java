package pe.utp.autodev.fachada;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.apache.commons.validator.routines.EmailValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.dto.ClienteDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.util.Textos;
import pe.utp.autodev.util.ValidadorRuc;

/**
 * Fachada de clientes (patron Facade): registrar, editar (total o parcial) y listar (RF05, RF06, RF07 y RF15).
 * La vista solo llama a esta clase; aqui estan las validaciones y el uso del DAO.
 */
@ApplicationScoped
public class ClienteFacade {

    private static final Logger LOG = LoggerFactory.getLogger(ClienteFacade.class);

    @Inject
    private ClienteDAO clienteDAO;

    /**
     * Registra un cliente nuevo (RF05 y RF06).
     *
     * @param datos datos del formulario
     * @return cliente registrado con su id
     * @throws NegocioException si un dato no es valido o el RUC ya existe
     */
    public ClienteDTO registrar(ClienteDTO datos) {
        String ruc = datos.getRuc() == null ? null : datos.getRuc().trim();
        if (!ValidadorRuc.esValido(ruc)) {
            throw new NegocioException("El RUC debe tener 11 dígitos y empezar con 10, 15, 16, 17 o 20.");
        }
        if (clienteDAO.existeRuc(ruc)) {
            throw new NegocioException("El RUC " + ruc + " ya está registrado.");
        }
        Cliente c = new Cliente();
        c.setRuc(ruc);
        copiarDatos(datos, c);
        c.setFechaRegistro(LocalDate.now());
        c.setEstado(EstadoRegistro.ACTIVO);
        try {
            clienteDAO.guardar(c);
        } catch (PersistenceException ex) {
            // Por si otro usuario registro el mismo RUC al mismo tiempo (la BD tiene UNIQUE)
            LOG.warn("No se pudo registrar el cliente {}", ruc, ex);
            throw new NegocioException("No se pudo registrar el cliente. Verifique que el RUC no esté duplicado.");
        }
        LOG.info("Cliente registrado: {} {}", c.getId(), ruc);
        return ClienteDTO.desde(c);
    }

    /**
     * Edita razon social, contacto, correo y telefono (RF15). El RUC no se cambia.
     *
     * @param datos datos del formulario con el id del cliente
     * @return cliente actualizado
     * @throws NegocioException si el cliente no existe o un dato no es valido
     */
    public ClienteDTO actualizar(ClienteDTO datos) {
        Cliente c = clienteDAO.buscarPorId(datos.getId())
                .orElseThrow(() -> new NegocioException("El cliente no existe."));
        copiarDatos(datos, c);
        clienteDAO.actualizar(c);
        LOG.info("Cliente actualizado: {}", c.getId());
        return ClienteDTO.desde(c);
    }

    /**
     * Actualizacion parcial (PATCH de la API): solo cambia los campos que vienen con valor;
     * los demas se quedan como estan. Luego aplica las mismas validaciones que actualizar.
     *
     * @param id cliente a modificar
     * @param cambios campos nuevos (los vacios no se tocan)
     * @return cliente actualizado
     * @throws NegocioException si el cliente no existe o un dato no es valido
     */
    public ClienteDTO actualizarParcial(Integer id, ClienteDTO cambios) {
        ClienteDTO actual = buscar(id);
        if (cambios.getRazonSocial() != null) {
            actual.setRazonSocial(cambios.getRazonSocial());
        }
        if (cambios.getContacto() != null) {
            actual.setContacto(cambios.getContacto());
        }
        if (cambios.getCorreo() != null) {
            actual.setCorreo(cambios.getCorreo());
        }
        if (cambios.getTelefono() != null) {
            actual.setTelefono(cambios.getTelefono());
        }
        return actualizar(actual);
    }

    /** @return todos los clientes ordenados por id (RF07) */
    public List<ClienteDTO> listar() {
        return clienteDAO.listarTodos().stream()
                .sorted(Comparator.comparing(Cliente::getId))
                .map(ClienteDTO::desde)
                .toList();
    }

    /** @return clientes activos (para el combo al asignar licencias) */
    public List<ClienteDTO> listarActivos() {
        return clienteDAO.listarActivos().stream().map(ClienteDTO::desde).toList();
    }

    /**
     * @param id identificador del cliente
     * @return el cliente
     * @throws NegocioException si no existe
     */
    public ClienteDTO buscar(Integer id) {
        return clienteDAO.buscarPorId(id).map(ClienteDTO::desde)
                .orElseThrow(() -> new NegocioException("El cliente no existe."));
    }

    /**
     * Revisa un RUC antes de registrarlo (lo usa la validacion en vivo con Ajax).
     *
     * @param ruc RUC escrito por el usuario
     * @return mensaje para mostrar debajo del campo
     */
    public String revisarRuc(String ruc) {
        if (!ValidadorRuc.esValido(ruc)) {
            return "El RUC debe tener 11 dígitos y empezar con 10, 15, 16, 17 o 20.";
        }
        if (clienteDAO.existeRuc(ruc)) {
            return "El RUC " + ruc + " ya está registrado.";
        }
        return null;
    }

    /** Valida los datos editables y los copia a la entidad. */
    private static void copiarDatos(ClienteDTO datos, Cliente destino) {
        String razonSocial = Textos.normalizar(datos.getRazonSocial());
        String contacto = Textos.normalizar(datos.getContacto());
        String correo = datos.getCorreo() == null ? null : datos.getCorreo().trim().toLowerCase();
        String telefono = Textos.normalizar(datos.getTelefono());

        if (razonSocial == null) {
            throw new NegocioException("La razón social es obligatoria.");
        }
        if (contacto == null) {
            throw new NegocioException("El nombre de contacto es obligatorio.");
        }
        // Apache Commons Validator: revisa que el correo tenga un formato valido
        if (!EmailValidator.getInstance().isValid(correo)) {
            throw new NegocioException("Ingrese un correo electrónico válido.");
        }
        if (telefono != null && !telefono.matches("[0-9]{7,15}")) {
            throw new NegocioException("El teléfono debe tener entre 7 y 15 dígitos.");
        }
        destino.setRazonSocial(razonSocial);
        destino.setContacto(contacto);
        destino.setCorreo(correo);
        destino.setTelefono(telefono);
    }
}
