package pe.utp.autodev.tarea;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class ProgramadorVencimientosTest {

    private static final LocalTime HORA = LocalTime.of(0, 5);

    @Test
    void siAunNoEsLaHoraEsperaHastaHoy() {
        Duration espera = ProgramadorVencimientos.esperaHastaProxima(LocalDateTime.of(2026, 11, 26, 0, 1), HORA);
        assertEquals(Duration.ofMinutes(4), espera);
    }

    @Test
    void siYaPasoLaHoraEsperaHastaManana() {
        Duration espera = ProgramadorVencimientos.esperaHastaProxima(LocalDateTime.of(2026, 11, 26, 10, 5), HORA);
        assertEquals(Duration.ofHours(14), espera);
    }

    @Test
    void justoALaHoraProgramaParaElDiaSiguiente() {
        Duration espera = ProgramadorVencimientos.esperaHastaProxima(LocalDateTime.of(2026, 11, 26, 0, 5), HORA);
        assertEquals(Duration.ofDays(1), espera);
    }
}
