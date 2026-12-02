package pe.utp.autodev.dao;

import java.util.Optional;
import pe.utp.autodev.entidad.Usuario;

/** Acceso a datos de usuarios del portal. */
public interface UsuarioDAO extends GenericDAO<Usuario, Integer> {

    /**
     * @param correo correo de acceso (no distingue mayusculas)
     * @return el usuario si existe
     */
    Optional<Usuario> buscarPorCorreo(String correo);
}
