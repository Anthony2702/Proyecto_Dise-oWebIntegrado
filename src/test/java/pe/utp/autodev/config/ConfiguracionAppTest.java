package pe.utp.autodev.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfiguracionAppTest {

    @TempDir
    Path carpeta;

    private static Properties props(String... claveValor) {
        Properties p = new Properties();
        for (int i = 0; i < claveValor.length; i += 2) {
            p.setProperty(claveValor[i], claveValor[i + 1]);
        }
        return p;
    }

    @Test
    void usaLosValoresPorDefectoSiNoHayArchivoExterno() {
        ConfiguracionApp cfg = new ConfiguracionApp(
                props("autodev.db.usuario", "root"),
                carpeta.resolve("no-existe.properties"),
                new Properties());

        assertEquals("root", cfg.obtener("autodev.db.usuario"));
    }

    @Test
    void elArchivoExternoReemplazaLosValoresPorDefecto() throws IOException {
        Path externo = carpeta.resolve("autodev.properties");
        Files.writeString(externo, "autodev.db.usuario=autodev_app\n");

        ConfiguracionApp cfg = new ConfiguracionApp(
                props("autodev.db.usuario", "root"), externo, new Properties());

        assertEquals("autodev_app", cfg.obtener("autodev.db.usuario"));
    }

    @Test
    void laPropiedadDelSistemaTieneLaMayorPrioridad() throws IOException {
        Path externo = carpeta.resolve("autodev.properties");
        Files.writeString(externo, "autodev.db.usuario=autodev_app\n");

        ConfiguracionApp cfg = new ConfiguracionApp(
                props("autodev.db.usuario", "root"), externo,
                props("autodev.db.usuario", "desde_sistema", "java.version", "21"));

        assertEquals("desde_sistema", cfg.obtener("autodev.db.usuario"));
    }

    @Test
    void ignoraPropiedadesDelSistemaQueNoSonDeLaAplicacion() {
        ConfiguracionApp cfg = new ConfiguracionApp(
                new Properties(), carpeta.resolve("x"), props("java.version", "21"));

        assertEquals("sin valor", cfg.obtener("java.version", "sin valor"));
    }

    @Test
    void lanzaErrorSiFaltaUnaClaveObligatoria() {
        ConfiguracionApp cfg = new ConfiguracionApp(
                new Properties(), carpeta.resolve("x"), new Properties());

        assertThrows(IllegalStateException.class, () -> cfg.obtener("autodev.db.url"));
    }

    @Test
    void devuelveElEnteroPorDefectoSiElValorNoEsNumerico() {
        ConfiguracionApp cfg = new ConfiguracionApp(
                props("autodev.db.pool.maximo", "diez"), carpeta.resolve("x"), new Properties());

        assertEquals(10, cfg.obtenerEntero("autodev.db.pool.maximo", 10));
    }

    @Test
    void leeEnterosValidos() {
        ConfiguracionApp cfg = new ConfiguracionApp(
                props("autodev.vencimiento.dias", " 45 "), carpeta.resolve("x"), new Properties());

        assertEquals(45, cfg.obtenerEntero("autodev.vencimiento.dias", 30));
    }

    @Test
    void devuelveSoloLasClavesConElPrefijoIndicado() {
        ConfiguracionApp cfg = new ConfiguracionApp(
                props("autodev.db.url", "jdbc:mysql://x", "autodev.db.usuario", "root",
                      "autodev.vencimiento.dias", "30"),
                carpeta.resolve("x"), new Properties());

        Properties db = cfg.conPrefijo("autodev.db.");

        assertEquals(2, db.size());
        assertEquals("root", db.getProperty("usuario"));
    }
}
