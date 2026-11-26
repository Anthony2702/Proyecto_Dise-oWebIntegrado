package pe.utp.autodev.persistencia;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.config.ConfiguracionApp;

/**
 * Crea y guarda la unica {@link EntityManagerFactory} de la aplicacion.
 *
 * <p>La unidad de persistencia {@value #UNIDAD} se define en
 * {@code META-INF/persistence.xml}; los datos de conexion y el tamano del pool HikariCP
 * se completan desde {@link ConfiguracionApp} para no tener credenciales en el codigo.</p>
 */
public final class FabricaEntityManager {

    /** Nombre de la unidad de persistencia en persistence.xml. */
    public static final String UNIDAD = "autodevPU";

    private static final Logger LOG = LoggerFactory.getLogger(FabricaEntityManager.class);

    private static EntityManagerFactory emf;

    private FabricaEntityManager() {
    }

    /**
     * Devuelve la fabrica, creandola la primera vez.
     *
     * @return fabrica abierta
     */
    public static synchronized EntityManagerFactory obtener() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(UNIDAD, propiedades(ConfiguracionApp.getInstancia()));
            LOG.info("Unidad de persistencia {} iniciada", UNIDAD);
        }
        return emf;
    }

    /** Cierra la fabrica y el pool de conexiones. Se llama al detener la aplicacion. */
    public static synchronized void cerrar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            LOG.info("Unidad de persistencia {} cerrada", UNIDAD);
        }
        emf = null;
    }

    /**
     * Traduce la configuracion de la aplicacion a propiedades de JPA, Hibernate y HikariCP.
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
