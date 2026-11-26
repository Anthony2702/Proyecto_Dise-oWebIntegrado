package pe.utp.autodev.dao.jpa;

import java.util.Optional;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.entidad.Usuario;

/** Implementacion JPA de {@link UsuarioDAO}. */
public class UsuarioJpaDAO extends GenericJpaDAO<Usuario, Integer> implements UsuarioDAO {

    public UsuarioJpaDAO() {
        super(Usuario.class);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return em().createQuery("select u from Usuario u where lower(u.correo) = lower(:correo)", Usuario.class)
                .setParameter("correo", correo)
                .getResultStream()
                .findFirst();
    }
}
