package pe.utp.autodev.config;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.persistencia.FabricaEntityManager;

/**
 * Se ejecuta cuando Tomcat inicia y detiene la aplicacion.
 * Al detenerla cierra la conexion JPA y libera el driver de MySQL; si no se libera,
 * Tomcat muestra un aviso de memoria al redesplegar.
 */
@WebListener
public class CicloDeVidaAplicacion implements ServletContextListener {

    private static final Logger LOG = LoggerFactory.getLogger(CicloDeVidaAplicacion.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        LOG.info("Portal AUTODEV iniciado en {}", sce.getServletContext().getContextPath());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        FabricaEntityManager.cerrar();
        for (Driver driver : Collections.list(DriverManager.getDrivers())) {
            if (driver.getClass().getClassLoader() == getClass().getClassLoader()) {
                try {
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException ex) {
                    LOG.warn("No se pudo liberar el driver {}", driver, ex);
                }
            }
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
        LOG.info("Portal AUTODEV detenido");
    }
}
