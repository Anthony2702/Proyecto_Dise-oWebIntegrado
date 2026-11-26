package pe.utp.autodev.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.time.Clock;
import java.time.LocalTime;
import java.time.ZoneId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.dao.jpa.ClienteJpaDAO;
import pe.utp.autodev.dao.jpa.LicenciaJpaDAO;
import pe.utp.autodev.dao.jpa.ProductoJpaDAO;
import pe.utp.autodev.fachada.LicenciaFacade;
import pe.utp.autodev.persistencia.FabricaEntityManager;
import pe.utp.autodev.persistencia.UnidadDeTrabajoJpa;
import pe.utp.autodev.tarea.ProgramadorVencimientos;

/**
 * Escucha el arranque y la detencion de la aplicacion en Tomcat.
 *
 * <p>Al iniciar programa la actualizacion diaria de licencias vencidas; al detener
 * cancela la tarea y cierra la unidad de persistencia y el pool de conexiones.</p>
 */
@WebListener
public class CicloDeVidaAplicacion implements ServletContextListener {

    /** Zona horaria de la empresa. */
    public static final ZoneId ZONA = ZoneId.of("America/Lima");

    private static final Logger LOG = LoggerFactory.getLogger(CicloDeVidaAplicacion.class);

    private ProgramadorVencimientos programador;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ConfiguracionApp cfg = ConfiguracionApp.getInstancia();
        Clock reloj = Clock.system(ZONA);
        LicenciaFacade licencias = new LicenciaFacade(new LicenciaJpaDAO(), new ClienteJpaDAO(),
                new ProductoJpaDAO(), new UnidadDeTrabajoJpa(FabricaEntityManager.obtener()), reloj,
                cfg.obtenerEntero("autodev.vencimiento.dias-criticos", 30));
        programador = new ProgramadorVencimientos(licencias, reloj,
                LocalTime.parse(cfg.obtener("autodev.vencimiento.hora", "00:05")));
        programador.iniciar();
        LOG.info("Portal AUTODEV iniciado en {}", sce.getServletContext().getContextPath());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (programador != null) {
            programador.detener();
        }
        FabricaEntityManager.cerrar();
        LOG.info("Portal AUTODEV detenido");
    }
}
