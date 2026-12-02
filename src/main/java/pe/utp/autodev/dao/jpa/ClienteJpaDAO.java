package pe.utp.autodev.dao.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Optional;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;

/** DAO de clientes con JPA: consultas por RUC y de clientes activos. */
@ApplicationScoped
public class ClienteJpaDAO extends GenericJpaDAO<Cliente, Integer> implements ClienteDAO {

    /** Constructor que usa CDI. */
    public ClienteJpaDAO() {
        super(Cliente.class);
    }

    /** Constructor para pruebas. @param emf fabrica de EntityManager */
    public ClienteJpaDAO(EntityManagerFactory emf) {
        super(Cliente.class, emf);
    }

    @Override
    public Optional<Cliente> buscarPorRuc(String ruc) {
        return consultar(em -> em.createQuery("select c from Cliente c where c.ruc = :ruc", Cliente.class)
                .setParameter("ruc", ruc)
                .getResultStream()
                .findFirst());
    }

    @Override
    public boolean existeRuc(String ruc) {
        return consultar(em -> em.createQuery("select count(c) from Cliente c where c.ruc = :ruc", Long.class)
                .setParameter("ruc", ruc)
                .getSingleResult() > 0);
    }

    @Override
    public List<Cliente> listarActivos() {
        return consultar(em -> em.createQuery(
                        "select c from Cliente c where c.estado = :estado order by c.razonSocial", Cliente.class)
                .setParameter("estado", EstadoRegistro.ACTIVO)
                .getResultList());
    }

    @Override
    public long contarActivos() {
        return consultar(em -> em.createQuery("select count(c) from Cliente c where c.estado = :estado", Long.class)
                .setParameter("estado", EstadoRegistro.ACTIVO)
                .getSingleResult());
    }
}
