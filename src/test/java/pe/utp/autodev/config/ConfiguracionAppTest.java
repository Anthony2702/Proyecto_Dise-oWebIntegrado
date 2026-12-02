package pe.utp.autodev.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Pruebas de la configuracion externa (correccion del APF1: no tener la clave en el codigo). */
class ConfiguracionAppTest {

    @TempDir
    Path carpeta;

    private static Properties valores(String clave, String valor) {
        Properties p = new Properties();
        p.setProperty(clave, valor);
        return p;
    }

    @Test
    void usaElValorPorDefectoSiNoHayArchivoExterno() {
        ConfiguracionApp cfg = new ConfiguracionApp(valores("autodev.db.usuario", "root"),
                carpeta.resolve("no-existe.properties"));
        assertEquals("root", cfg.obtener("autodev.db.usuario"));
    }

    @Test
    void elArchivoExternoReemplazaAlValorPorDefecto() throws IOException {
        Path externo = carpeta.resolve("autodev.properties");
        Files.writeString(externo, "autodev.db.usuario=autodev_app\n");

        ConfiguracionApp cfg = new ConfiguracionApp(valores("autodev.db.usuario", "root"), externo);

        assertEquals("autodev_app", cfg.obtener("autodev.db.usuario"));
    }

    @Test
    void avisaSiFaltaUnaPropiedadObligatoria() {
        ConfiguracionApp cfg = new ConfiguracionApp(new Properties(), null);
        assertThrows(IllegalStateException.class, () -> cfg.obtener("autodev.db.url"));
    }

    @Test
    void siElNumeroNoEsValidoUsaElValorPorDefecto() {
        ConfiguracionApp cfg = new ConfiguracionApp(valores("autodev.db.pool.maximo", "diez"), null);
        assertEquals(10, cfg.obtenerEntero("autodev.db.pool.maximo", 10));
    }
}
