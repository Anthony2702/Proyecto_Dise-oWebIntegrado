package pe.utp.autodev.fachada;

import com.google.common.base.Preconditions;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.dto.UsuarioSesionDTO;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Usuario;
import pe.utp.autodev.persistencia.UnidadDeTrabajo;
import pe.utp.autodev.util.Claves;
import pe.utp.autodev.util.Textos;

/** Caso de uso de inicio de sesion (RF01) con claves BCrypt (patron Facade). */
public class AutenticacionFacade {

    private static final Logger LOG = LoggerFactory.getLogger(AutenticacionFacade.class);

    /** Resumen de una clave ficticia: iguala el tiempo de respuesta cuando el correo no existe. */
    private static final String RESUMEN_FICTICIO = Claves.resumir("clave-ficticia-para-igualar-tiempos");

    private final UsuarioDAO usuarios;
    private final UnidadDeTrabajo uow;

    /**
     * @param usuarios acceso a datos de usuarios
     * @param uow unidad de trabajo
     */
    public AutenticacionFacade(UsuarioDAO usuarios, UnidadDeTrabajo uow) {
        this.usuarios = Preconditions.checkNotNull(usuarios);
        this.uow = Preconditions.checkNotNull(uow);
    }

    /**
     * Verifica el correo y la clave.
     *
     * @param correo correo de acceso
     * @param clave clave en texto plano
     * @return datos de sesion si las credenciales son correctas y el usuario esta activo
     */
    public Optional<UsuarioSesionDTO> autenticar(String correo, String clave) {
        if (StringUtils.isBlank(correo) || StringUtils.isEmpty(clave)) {
            return Optional.empty();
        }
        String correoLimpio = correo.trim().toLowerCase();
        Optional<Usuario> usuario = uow.consultar(() -> usuarios.buscarPorCorreo(correoLimpio));

        if (usuario.isEmpty()) {
            Claves.coincide(clave, RESUMEN_FICTICIO);
            LOG.warn("Acceso rechazado: correo no registrado {}", Textos.paraLog(correoLimpio));
            return Optional.empty();
        }
        Usuario u = usuario.get();
        boolean claveCorrecta = Claves.coincide(clave, u.getClave());
        if (!claveCorrecta || u.getEstado() != EstadoRegistro.ACTIVO) {
            LOG.warn("Acceso rechazado para {} ({})", Textos.paraLog(correoLimpio),
                    claveCorrecta ? "usuario inactivo" : "clave incorrecta");
            return Optional.empty();
        }
        LOG.info("Inicio de sesion: {}", u.getCorreo());
        return Optional.of(UsuarioSesionDTO.desde(u));
    }
}
