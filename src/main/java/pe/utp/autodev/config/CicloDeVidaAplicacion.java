package pe.utp.autodev.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.persistencia.FabricaEntityManager;

/**
 * Escucha el arranque y la detencion de la aplicacion en Tomcat.
 * Al detenerla cierra la unidad de persistencia y el pool de conexiones.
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
        LOG.info("Portal AUTODEV detenido");
    }
}
