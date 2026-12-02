package pe.utp.autodev.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClavesTest {

    @Test
    void elResumenTiene60CaracteresYNoContieneLaClave() {
        String resumen = Claves.resumir("admin123");
        assertEquals(60, resumen.length());
        assertTrue(resumen.startsWith("$2"));
        assertFalse(resumen.contains("admin123"));
    }

    @Test
    void dosResumenesDeLaMismaClaveSonDistintosPorLaSal() {
        assertNotEquals(Claves.resumir("admin123"), Claves.resumir("admin123"));
    }

    @Test
    void verificaLaClaveCorrectaYRechazaLaIncorrecta() {
        String resumen = Claves.resumir("admin123");
        assertTrue(Claves.coincide("admin123", resumen));
        assertFalse(Claves.coincide("Admin123", resumen));
    }

    @Test
    void noAceptaResumenesInvalidosNiClavesEnTextoPlano() {
        assertFalse(Claves.coincide("admin123", "admin123"));
        assertFalse(Claves.coincide("admin123", null));
        assertFalse(Claves.coincide(null, Claves.resumir("x")));
    }
}
