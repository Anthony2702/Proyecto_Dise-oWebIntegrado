package pe.utp.autodev.dao.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManagerFactory;
import java.util.Optional;
import pe.utp.autodev.dao.UsuarioDAO;
import pe.utp.autodev.entidad.Usuario;

/** DAO de usuarios con JPA: busca usuarios por correo para el inicio de sesion. */
@ApplicationScoped
public class UsuarioJpaDAO extends GenericJpaDAO<Usuario, Integer> implements UsuarioDAO {

    /** Constructor que usa CDI. */
    public UsuarioJpaDAO() {
        super(Usuario.class);
    }

    /** Constructor para pruebas. @param emf fabrica de EntityManager */
    public UsuarioJpaDAO(EntityManagerFactory emf) {
        super(Usuario.class, emf);
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return consultar(em -> em.createQuery(
                        "select u from Usuario u where lower(u.correo) = lower(:correo)", Usuario.class)
                .setParameter("correo", correo)
                .getResultStream()
                .findFirst());
    }
}
