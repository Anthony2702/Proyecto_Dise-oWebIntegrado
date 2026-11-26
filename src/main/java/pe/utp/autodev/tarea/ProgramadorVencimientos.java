package pe.utp.autodev.tarea;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pe.utp.autodev.fachada.LicenciaFacade;

/**
 * Tarea programada que marca como VENCIDA las licencias cuya fecha de fin ya paso (RF18).
 * Se ejecuta al iniciar la aplicacion y luego todos los dias a la hora indicada.
 */
public class ProgramadorVencimientos {

    private static final Logger LOG = LoggerFactory.getLogger(ProgramadorVencimientos.class);

    private final LicenciaFacade licencias;
    private final Clock reloj;
    private final LocalTime hora;
    private ScheduledExecutorService ejecutor;

    /**
     * @param licencias fachada de licencias
     * @param reloj reloj con la zona horaria de la empresa
     * @param hora hora diaria de ejecucion
     */
    public ProgramadorVencimientos(LicenciaFacade licencias, Clock reloj, LocalTime hora) {
        this.licencias = licencias;
        this.reloj = reloj;
        this.hora = hora;
    }

    /** Inicia la tarea en un hilo propio. */
    public synchronized void iniciar() {
        if (ejecutor != null) {
            return;
        }
        ejecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread hilo = new Thread(r, "autodev-vencimientos");
            hilo.setDaemon(true);
            return hilo;
        });
        ejecutor.execute(this::ejecutar);
        Duration espera = esperaHastaProxima(LocalDateTime.now(reloj), hora);
        ejecutor.scheduleAtFixedRate(this::ejecutar, espera.toMillis(), TimeUnit.DAYS.toMillis(1),
                TimeUnit.MILLISECONDS);
        LOG.info("Actualizacion diaria de vencimientos programada a las {} (primera en {} min)",
                hora, espera.toMinutes());
    }

    /** Detiene la tarea. */
    public synchronized void detener() {
        if (ejecutor != null) {
            ejecutor.shutdownNow();
            ejecutor = null;
        }
    }

    /** Ejecuta una actualizacion; los errores se registran para no cancelar las siguientes. */
    void ejecutar() {
        try {
            int cambiadas = licencias.actualizarVencidas();
            LOG.info("Licencias marcadas como VENCIDA: {}", cambiadas);
        } catch (RuntimeException ex) {
            LOG.error("Fallo la actualizacion de vencimientos", ex);
        }
    }

    /**
     * Tiempo que falta hasta la siguiente ejecucion.
     *
     * @param ahora fecha y hora actual
     * @param hora hora diaria de ejecucion
     * @return espera hasta hoy a esa hora, o hasta manana si ya paso
     */
    static Duration esperaHastaProxima(LocalDateTime ahora, LocalTime hora) {
        LocalDateTime proxima = ahora.toLocalDate().atTime(hora);
        if (!proxima.isAfter(ahora)) {
            proxima = proxima.plusDays(1);
        }
        return Duration.between(ahora, proxima);
    }
}
