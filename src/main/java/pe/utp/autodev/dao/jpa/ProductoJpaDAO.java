package pe.utp.autodev.dao.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import pe.utp.autodev.dao.ProductoDAO;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.entidad.Producto;

/** DAO de productos con JPA: lista el catalogo activo. */
@ApplicationScoped
public class ProductoJpaDAO extends GenericJpaDAO<Producto, Integer> implements ProductoDAO {

    /** Constructor que usa CDI. */
    public ProductoJpaDAO() {
        super(Producto.class);
    }

    /** Constructor para pruebas. @param emf fabrica de EntityManager */
    public ProductoJpaDAO(EntityManagerFactory emf) {
        super(Producto.class, emf);
    }

    @Override
    public List<Producto> listarActivos() {
        return consultar(em -> em.createQuery(
                        "select p from Producto p where p.estado = :estado order by p.nombre", Producto.class)
                .setParameter("estado", EstadoRegistro.ACTIVO)
                .getResultList());
    }
}
