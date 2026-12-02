package pe.utp.autodev.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManagerFactory;
import pe.utp.autodev.persistencia.FabricaEntityManager;

/**
 * Le dice a CDI como crear la conexion JPA para inyectarla con @Inject en los DAO.
 * Al detener la aplicacion, CDI llama a cerrar() y se libera el pool de conexiones.
 */
@ApplicationScoped
public class Recursos {

    /** @return la fabrica de EntityManager (una sola para toda la aplicacion) */
    @Produces
    @ApplicationScoped
    public EntityManagerFactory entityManagerFactory() {
        return FabricaEntityManager.obtener();
    }

    /** @param emf fabrica creada por entityManagerFactory() */
    public void cerrar(@Disposes EntityManagerFactory emf) {
        FabricaEntityManager.cerrar();
    }
}
