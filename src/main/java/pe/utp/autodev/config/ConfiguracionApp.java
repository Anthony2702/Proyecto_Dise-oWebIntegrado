package pe.utp.autodev.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Lee la configuracion de la aplicacion (datos de MySQL, pool, dias criticos...).
 *
 * 1. Primero carga autodev.properties que viene dentro del WAR (valores por defecto).
 * 2. Si existe un archivo externo, sus valores reemplazan a los anteriores. Asi se cambia
 *    la clave de MySQL sin recompilar. Ruta: -Dautodev.config=ruta o, si no se indica,
 *    la carpeta del usuario: ~/.autodev/autodev.properties (en Windows: C:/Users/usuario/.autodev).
 */
public final class ConfiguracionApp {

    /** Nombre del archivo de configuracion. */
    public static final String ARCHIVO = "autodev.properties";

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracionApp.class);

    private static ConfiguracionApp instancia;

    private final Properties propiedades = new Properties();

    /**
     * @param porDefecto valores que vienen en el WAR
     * @param archivoExterno archivo opcional fuera del WAR (se ignora si no existe)
     */
    ConfiguracionApp(Properties porDefecto, Path archivoExterno) {
        propiedades.putAll(porDefecto);
        if (archivoExterno != null && Files.isRegularFile(archivoExterno)) {
            try (Reader lector = Files.newBufferedReader(archivoExterno, StandardCharsets.UTF_8)) {
                propiedades.load(lector);
                LOG.info("Configuracion externa cargada desde {}", archivoExterno);
            } catch (IOException ex) {
                LOG.warn("No se pudo leer la configuracion externa {}", archivoExterno, ex);
            }
        }
    }

    /** @return la configuracion de la aplicacion (se carga una sola vez) */
    public static synchronized ConfiguracionApp getInstancia() {
        if (instancia == null) {
            instancia = new ConfiguracionApp(leerDelWar(), rutaArchivoExterno());
        }
        return instancia;
    }

    /**
     * @param clave nombre de la propiedad
     * @return su valor
     * @throws IllegalStateException si la propiedad no existe
     */
    public String obtener(String clave) {
        String valor = propiedades.getProperty(clave);
        if (valor == null) {
            throw new IllegalStateException("Falta la propiedad de configuracion: " + clave);
        }
        return valor.trim();
    }

    /**
     * @param clave nombre de la propiedad
     * @param porDefecto valor si no existe
     * @return su valor o el valor por defecto
     */
    public String obtener(String clave, String porDefecto) {
        String valor = propiedades.getProperty(clave);
        return valor == null ? porDefecto : valor.trim();
    }

    /**
     * @param clave nombre de la propiedad
     * @param porDefecto valor si no existe o no es un numero
     * @return su valor como entero
     */
    public int obtenerEntero(String clave, int porDefecto) {
        try {
            return Integer.parseInt(obtener(clave, String.valueOf(porDefecto)));
        } catch (NumberFormatException ex) {
            LOG.warn("La propiedad {} no es un numero valido", clave);
            return porDefecto;
        }
    }

    /** Ruta del archivo externo: -Dautodev.config o ~/.autodev/autodev.properties. */
    static Path rutaArchivoExterno() {
        String ruta = System.getProperty("autodev.config");
        if (ruta == null || ruta.isBlank()) {
            return Path.of(System.getProperty("user.home"), ".autodev", ARCHIVO);
        }
        return Path.of(ruta);
    }

    /** Lee autodev.properties de dentro del WAR. */
    private static Properties leerDelWar() {
        Properties p = new Properties();
        try (InputStream in = ConfiguracionApp.class.getClassLoader().getResourceAsStream(ARCHIVO)) {
            if (in != null) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException ex) {
            LOG.warn("No se pudo leer {} del WAR", ARCHIVO, ex);
        }
        return p;
    }
}
