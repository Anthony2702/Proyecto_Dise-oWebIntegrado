package pe.utp.autodev.dao.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.DiagnosticoDAO;

/** DAO del diagnostico: pide la version de MySQL para saber si la conexion funciona. */
@ApplicationScoped
public class DiagnosticoJpaDAO implements DiagnosticoDAO {

    private static final Logger LOG = LoggerFactory.getLogger(DiagnosticoJpaDAO.class);

    @Inject
    private EntityManagerFactory emf;

    @Override
    public String obtenerVersionBaseDatos() {
        EntityManager em = emf.createEntityManager();
        try {
            return String.valueOf(em.createNativeQuery("SELECT VERSION()").getSingleResult());
        } catch (RuntimeException ex) {
            LOG.error("Diagnostico: fallo la conexion a la base de datos", ex);
            return null;
        } finally {
            em.close();
        }
    }
}
