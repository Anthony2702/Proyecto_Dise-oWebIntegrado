package pe.utp.autodev.tarea;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.fachada.LicenciaFacade;

/**
 * Tarea automatica que marca como VENCIDA las licencias cuya fecha de fin ya paso
 * (RF18, correccion pendiente del APF1). Corre al iniciar la aplicacion y luego cada 24 horas.
 */
@ApplicationScoped
public class ProgramadorVencimientos {

    private static final Logger LOG = LoggerFactory.getLogger(ProgramadorVencimientos.class);

    @Inject
    private LicenciaFacade licenciaFacade;

    private ScheduledExecutorService ejecutor;

    /**
     * CDI llama a este metodo cuando la aplicacion termina de iniciar.
     *
     * @param evento evento de inicio (no se usa)
     */
    void iniciar(@Observes @Initialized(ApplicationScoped.class) Object evento) {
        ejecutor = Executors.newSingleThreadScheduledExecutor();
        ejecutor.scheduleAtFixedRate(this::actualizar, 0, 24, TimeUnit.HOURS);
        LOG.info("Tarea de vencimientos programada cada 24 horas");
    }

    /** Marca las licencias vencidas. Si falla, solo lo registra para no detener la tarea. */
    void actualizar() {
        try {
            int cambiadas = licenciaFacade.actualizarVencidas();
            LOG.info("Licencias marcadas como VENCIDA: {}", cambiadas);
        } catch (RuntimeException ex) {
            LOG.error("Fallo la actualizacion de vencimientos", ex);
        }
    }

    /** Detiene la tarea cuando se apaga la aplicacion. */
    @PreDestroy
    void detener() {
        if (ejecutor != null) {
            ejecutor.shutdownNow();
        }
    }
}
