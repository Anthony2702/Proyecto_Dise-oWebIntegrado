package pe.utp.autodev.fachada;

import com.google.common.base.Strings;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Usuario;
import pe.utp.autodev.excepcion.NegocioException;
import pe.utp.autodev.util.Claves;

/**
 * Fachada del inicio de sesion (RF01).
 * Busca al usuario por correo, revisa que este activo y compara la clave con BCrypt.
 *
 * Contra ataques de fuerza bruta: despues de 5 intentos fallidos con el mismo correo,
 * ese correo queda bloqueado 5 minutos.
 */
@ApplicationScoped
public class AutenticacionFacade {

    private static final Logger LOG = LoggerFactory.getLogger(AutenticacionFacade.class);

    private static final int MAXIMO_INTENTOS = 5;
    private static final int MINUTOS_BLOQUEO = 5;

    @Inject
    private UsuarioDAO usuarioDAO;

    /** Intentos fallidos por correo. ConcurrentHashMap porque varios usuarios entran a la vez. */
    private final Map<String, Integer> intentosFallidos = new ConcurrentHashMap<>();

    /** Hasta cuando esta bloqueado cada correo. */
    private final Map<String, LocalDateTime> bloqueadoHasta = new ConcurrentHashMap<>();

    /**
     * @param correo correo de acceso
     * @param clave clave escrita por el usuario
     * @return los datos del usuario si puede ingresar; vacio si el correo o la clave no son correctos
     * @throws NegocioException si el correo esta bloqueado por demasiados intentos fallidos
     */
    public Optional<UsuarioSesionDTO> autenticar(String correo, String clave) {
        // Guava: Strings.isNullOrEmpty revisa null y texto vacio a la vez
        if (Strings.isNullOrEmpty(correo) || Strings.isNullOrEmpty(clave)) {
            return Optional.empty();
        }
        String llave = correo.trim().toLowerCase();

        LocalDateTime hasta = bloqueadoHasta.get(llave);
        if (hasta != null && LocalDateTime.now().isBefore(hasta)) {
            LOG.warn("Intento de acceso a un correo bloqueado: {}", llave);
            throw new NegocioException("Demasiados intentos fallidos. Intente de nuevo en "
                    + MINUTOS_BLOQUEO + " minutos.");
        }

        Optional<Usuario> encontrado = usuarioDAO.buscarPorCorreo(llave);
        if (encontrado.isEmpty()
                || encontrado.get().getEstado() != EstadoRegistro.ACTIVO
                || !Claves.coincide(clave, encontrado.get().getClave())) {
            registrarFallo(llave);
            return Optional.empty();
        }

        intentosFallidos.remove(llave);
        bloqueadoHasta.remove(llave);
        LOG.info("Inicio de sesion: {}", llave);
        return Optional.of(UsuarioSesionDTO.desde(encontrado.get()));
    }

    /** Suma un intento fallido y bloquea el correo al llegar al maximo. */
    private void registrarFallo(String llave) {
        int intentos = intentosFallidos.merge(llave, 1, Integer::sum);
        LOG.warn("Acceso rechazado para {} (intento {} de {})", llave, intentos, MAXIMO_INTENTOS);
        if (intentos >= MAXIMO_INTENTOS) {
            bloqueadoHasta.put(llave, LocalDateTime.now().plusMinutes(MINUTOS_BLOQUEO));
            intentosFallidos.remove(llave);
            LOG.warn("Correo bloqueado {} minutos por intentos fallidos: {}", MINUTOS_BLOQUEO, llave);
        }
    }
}
