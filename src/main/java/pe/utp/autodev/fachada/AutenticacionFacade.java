package pe.utp.autodev.fachada;

import com.google.common.base.Strings;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Usuario;
import pe.utp.autodev.util.Claves;

/**
 * Fachada del inicio de sesion (RF01).
 * Busca al usuario por correo, revisa que este activo y compara la clave con BCrypt.
 */
@ApplicationScoped
public class AutenticacionFacade {

    private static final Logger LOG = LoggerFactory.getLogger(AutenticacionFacade.class);

    @Inject
    private UsuarioDAO usuarioDAO;

    /**
     * @param correo correo de acceso
     * @param clave clave escrita por el usuario
     * @return los datos del usuario si puede ingresar; vacio si no
     */
    public Optional<UsuarioSesionDTO> autenticar(String correo, String clave) {
        // Guava: Strings.isNullOrEmpty revisa null y texto vacio a la vez
        if (Strings.isNullOrEmpty(correo) || Strings.isNullOrEmpty(clave)) {
            return Optional.empty();
        }
        Optional<Usuario> encontrado = usuarioDAO.buscarPorCorreo(correo.trim());
        if (encontrado.isEmpty()) {
            LOG.warn("Intento de acceso con un correo no registrado");
            return Optional.empty();
        }
        Usuario u = encontrado.get();
        if (u.getEstado() != EstadoRegistro.ACTIVO || !Claves.coincide(clave, u.getClave())) {
            LOG.warn("Acceso rechazado para {}", u.getCorreo());
            return Optional.empty();
        }
        LOG.info("Inicio de sesion: {}", u.getCorreo());
        return Optional.of(UsuarioSesionDTO.desde(u));
    }
}
