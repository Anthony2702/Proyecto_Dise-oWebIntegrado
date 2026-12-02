package pe.utp.autodev.entidad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LicenciaTest {

    private static Producto producto(String precio) {
        Producto p = new Producto();
        p.setPrecioAnual(new BigDecimal(precio));
        return p;
    }

    @Test
    void unaLicenciaAnualTerminaUnAnioDespuesYCuestaElPrecioDelProducto() {
        Cliente c = new Cliente();
        Producto p = producto("1200.00");

        Licencia l = Licencia.anual(c, p, LocalDate.of(2026, 3, 10));

        assertSame(c, l.getCliente());
        assertEquals(LocalDate.of(2027, 3, 10), l.getFechaFin());
        assertEquals(new BigDecimal("1200.00"), l.getMontoContrato());
        assertEquals(EstadoLicencia.VIGENTE, l.getEstado());
    }

    @Test
    void elVeintinueveDeFebreroTerminaElVeintiochoDelAnioSiguiente() {
        Licencia l = Licencia.anual(new Cliente(), producto("1"), LocalDate.of(2028, 2, 29));
        assertEquals(LocalDate.of(2029, 2, 28), l.getFechaFin());
    }

    @Test
    void soloSePuedeAnularUnaLicenciaVigente() {
        Licencia l = Licencia.anual(new Cliente(), producto("1"), LocalDate.of(2026, 1, 1));
        l.anular();
        assertEquals(EstadoLicencia.ANULADA, l.getEstado());

        assertThrows(IllegalStateException.class, l::anular);
    }
}
