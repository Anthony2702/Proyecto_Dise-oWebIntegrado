package pe.utp.autodev.dao.jpa;

import java.util.List;
import java.util.Optional;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;

/** Implementacion JPA de {@link ClienteDAO}. */
public class ClienteJpaDAO extends GenericJpaDAO<Cliente, Integer> implements ClienteDAO {

    public ClienteJpaDAO() {
        super(Cliente.class);
    }

    @Override
    public Optional<Cliente> buscarPorRuc(String ruc) {
        return em().createQuery("select c from Cliente c where c.ruc = :ruc", Cliente.class)
                .setParameter("ruc", ruc)
                .getResultStream()
                .findFirst();
    }

    @Override
    public boolean existeRuc(String ruc) {
        return em().createQuery("select count(c) from Cliente c where c.ruc = :ruc", Long.class)
                .setParameter("ruc", ruc)
                .getSingleResult() > 0;
    }

    @Override
    public List<Cliente> listarActivos() {
        return em().createQuery(
                        "select c from Cliente c where c.estado = :estado order by c.razonSocial", Cliente.class)
                .setParameter("estado", EstadoRegistro.ACTIVO)
                .getResultList();
    }

    @Override
    public long contarActivos() {
        return em().createQuery("select count(c) from Cliente c where c.estado = :estado", Long.class)
                .setParameter("estado", EstadoRegistro.ACTIVO)
                .getSingleResult();
    }
}
