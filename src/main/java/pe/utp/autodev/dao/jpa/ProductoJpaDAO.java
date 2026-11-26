package pe.utp.autodev.dao.jpa;

import java.util.List;
import pe.utp.autodev.dao.ProductoDAO;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Producto;

/** Implementacion JPA de {@link ProductoDAO}. */
public class ProductoJpaDAO extends GenericJpaDAO<Producto, Integer> implements ProductoDAO {

    public ProductoJpaDAO() {
        super(Producto.class);
    }

    @Override
    public List<Producto> listarActivos() {
        return em().createQuery(
                        "select p from Producto p where p.estado = :estado order by p.nombre", Producto.class)
                .setParameter("estado", EstadoRegistro.ACTIVO)
                .getResultList();
    }
}
