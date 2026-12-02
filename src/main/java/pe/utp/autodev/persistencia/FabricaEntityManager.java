package pe.utp.autodev.persistencia;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.config.ConfiguracionApp;

/**
 * Crea la conexion JPA de toda la aplicacion (una sola EntityManagerFactory).
 *
 * La unidad de persistencia "autodevPU" esta en META-INF/persistence.xml.
 * La URL, el usuario, la clave y el tamano del pool NO estan en ese archivo:
 * se leen de autodev.properties (configuracion externa) para no tener claves en el codigo.
 */
public final class FabricaEntityManager {

    /** Nombre de la unidad de persistencia en persistence.xml. */
    public static final String UNIDAD = "autodevPU";

    private static final Logger LOG = LoggerFactory.getLogger(FabricaEntityManager.class);

    private static EntityManagerFactory emf;

    private FabricaEntityManager() {
    }

    /**
     * Devuelve la fabrica. La primera vez la crea (y con ella el pool HikariCP).
     *
     * @return fabrica de EntityManager
     */
    public static synchronized EntityManagerFactory obtener() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(UNIDAD, propiedades(ConfiguracionApp.getInstancia()));
            LOG.info("Conexion JPA iniciada");
        }
        return emf;
    }

    /** Cierra la fabrica y el pool de conexiones (se llama al detener la aplicacion). */
    public static synchronized void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            LOG.info("Conexion JPA cerrada");
        }
        emf = null;
    }

    /**
     * Pasa los datos de autodev.properties a las propiedades que entiende JPA/Hibernate.
     *
     * @param cfg configuracion de la aplicacion
     * @return propiedades que completan persistence.xml
     */
    static Map<String, Object> propiedades(ConfiguracionApp cfg) {
        Map<String, Object> p = new HashMap<>();
        p.put("jakarta.persistence.jdbc.url", cfg.obtener("autodev.db.url"));
        p.put("jakarta.persistence.jdbc.user", cfg.obtener("autodev.db.usuario"));
        p.put("jakarta.persistence.jdbc.password", cfg.obtener("autodev.db.clave", ""));
        p.put("hibernate.hikari.maximumPoolSize", String.valueOf(cfg.obtenerEntero("autodev.db.pool.maximo", 10)));
        p.put("hibernate.hikari.minimumIdle", String.valueOf(cfg.obtenerEntero("autodev.db.pool.minimo", 2)));
        return p;
    }
}
