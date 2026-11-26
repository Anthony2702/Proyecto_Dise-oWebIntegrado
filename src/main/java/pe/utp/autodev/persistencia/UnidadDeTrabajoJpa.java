package pe.utp.autodev.persistencia;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementacion JPA de {@link UnidadDeTrabajo} con transacciones RESOURCE_LOCAL.
 *
 * <p>Abre un {@link EntityManager} por caso de uso, lo publica en
 * {@link ContextoPersistencia} y lo cierra al terminar. Si ya hay una unidad de trabajo
 * activa en el hilo, reutiliza su transaccion.</p>
 */
public class UnidadDeTrabajoJpa implements UnidadDeTrabajo {

    private static final Logger LOG = LoggerFactory.getLogger(UnidadDeTrabajoJpa.class);

    private final EntityManagerFactory emf;

    /**
     * @param emf fabrica de la unidad de persistencia
     */
    public UnidadDeTrabajoJpa(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public <R> R ejecutar(Supplier<R> trabajo) {
        if (ContextoPersistencia.hayActivo()) {
            return trabajo.get();
        }
        EntityManager em = emf.createEntityManager();
        ContextoPersistencia.abrir(em);
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = trabajo.get();
            tx.commit();
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
                LOG.debug("Transaccion revertida: {}", ex.getMessage());
            }
            throw ex;
        } finally {
            ContextoPersistencia.cerrar();
            em.close();
        }
    }

    @Override
    public <R> R consultar(Supplier<R> consulta) {
        if (ContextoPersistencia.hayActivo()) {
            return consulta.get();
        }
        EntityManager em = emf.createEntityManager();
        ContextoPersistencia.abrir(em);
        try {
            return consulta.get();
        } finally {
            ContextoPersistencia.cerrar();
            em.close();
        }
    }
}
