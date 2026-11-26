package pe.utp.autodev.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuracion de la aplicacion leida desde archivos de propiedades.
 *
 * <p>Permite cambiar los datos de conexion y otros parametros sin recompilar.
 * Los valores se combinan en este orden (el ultimo gana):</p>
 * <ol>
 *   <li>{@code autodev.properties} empaquetado en el WAR (valores por defecto).</li>
 *   <li>Archivo externo indicado con {@code -Dautodev.config=ruta}, con la variable
 *       de entorno {@code AUTODEV_CONFIG} o, si no se indica, {@code ~/.autodev/autodev.properties}.</li>
 *   <li>Propiedades del sistema que empiezan con {@code autodev.}
 *       (por ejemplo {@code -Dautodev.db.clave=secreto}).</li>
 * </ol>
 *
 * @author Anthony Flores
 */
public final class ConfiguracionApp {

    /** Nombre del archivo de valores por defecto dentro del classpath. */
    public static final String RECURSO_POR_DEFECTO = "autodev.properties";

    /** Prefijo comun de todas las claves de la aplicacion. */
    public static final String PREFIJO = "autodev.";

    private static final Logger LOG = LoggerFactory.getLogger(ConfiguracionApp.class);

    private final Properties propiedades = new Properties();

    /**
     * Crea la configuracion combinando las tres fuentes.
     *
     * @param porDefecto valores empaquetados en la aplicacion
     * @param archivoExterno archivo opcional fuera del WAR; se ignora si no existe
     * @param sistema propiedades del sistema; solo se toman las que empiezan con {@value #PREFIJO}
     */
    ConfiguracionApp(Properties porDefecto, Path archivoExterno, Properties sistema) {
        propiedades.putAll(porDefecto);

        if (archivoExterno != null && Files.isRegularFile(archivoExterno)) {
            try (Reader lector = Files.newBufferedReader(archivoExterno, StandardCharsets.UTF_8)) {
                Properties externas = new Properties();
                externas.load(lector);
                propiedades.putAll(externas);
                LOG.info("Configuracion externa cargada desde {}", archivoExterno);
            } catch (IOException ex) {
                LOG.warn("No se pudo leer la configuracion externa {}", archivoExterno, ex);
            }
        }

        for (String clave : sistema.stringPropertyNames()) {
            if (clave.startsWith(PREFIJO)) {
                propiedades.setProperty(clave, sistema.getProperty(clave));
            }
        }
    }

    /**
     * Devuelve la configuracion unica de la aplicacion, cargandola la primera vez.
     *
     * @return configuracion compartida
     */
    public static ConfiguracionApp getInstancia() {
        return Contenedor.INSTANCIA;
    }

    /**
     * Valor obligatorio de una clave.
     *
     * @param clave nombre de la propiedad
     * @return valor sin espacios al inicio ni al final
     * @throws IllegalStateException si la clave no esta configurada
     */
    public String obtener(String clave) {
        String valor = propiedades.getProperty(clave);
        if (valor == null) {
            throw new IllegalStateException("Falta la propiedad de configuracion: " + clave);
        }
        return valor.trim();
    }

    /**
     * Valor opcional de una clave.
     *
     * @param clave nombre de la propiedad
     * @param porDefecto valor si la clave no existe
     * @return valor configurado o {@code porDefecto}
     */
    public String obtener(String clave, String porDefecto) {
        String valor = propiedades.getProperty(clave);
        return valor == null ? porDefecto : valor.trim();
    }

    /**
     * Valor entero de una clave.
     *
     * @param clave nombre de la propiedad
     * @param porDefecto valor si la clave no existe o no es un numero
     * @return entero configurado o {@code porDefecto}
     */
    public int obtenerEntero(String clave, int porDefecto) {
        String valor = obtener(clave, null);
        if (valor == null) {
            return porDefecto;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException ex) {
            LOG.warn("La propiedad {} no es un numero valido: '{}'", clave, valor);
            return porDefecto;
        }
    }

    /**
     * Subconjunto de propiedades que comparten un prefijo, sin el prefijo en la clave.
     *
     * @param prefijo por ejemplo {@code autodev.db.}
     * @return propiedades encontradas
     */
    public Properties conPrefijo(String prefijo) {
        Properties resultado = new Properties();
        for (String clave : propiedades.stringPropertyNames()) {
            if (clave.startsWith(prefijo)) {
                resultado.setProperty(clave.substring(prefijo.length()), propiedades.getProperty(clave).trim());
            }
        }
        return resultado;
    }

    /** Ruta del archivo externo segun la propiedad del sistema, la variable de entorno o la carpeta del usuario. */
    static Path rutaArchivoExterno() {
        String ruta = System.getProperty("autodev.config");
        if (ruta == null || ruta.isBlank()) {
            ruta = System.getenv("AUTODEV_CONFIG");
        }
        if (ruta == null || ruta.isBlank()) {
            return Path.of(System.getProperty("user.home"), ".autodev", RECURSO_POR_DEFECTO);
        }
        return Path.of(ruta);
    }

    private static Properties leerPorDefecto() {
        Properties p = new Properties();
        try (InputStream in = ConfiguracionApp.class.getClassLoader().getResourceAsStream(RECURSO_POR_DEFECTO)) {
            if (in != null) {
                p.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException ex) {
            LOG.warn("No se pudo leer {} del classpath", RECURSO_POR_DEFECTO, ex);
        }
        return p;
    }

    /** Carga perezosa y segura entre hilos (patron holder). */
    private static final class Contenedor {
        private static final ConfiguracionApp INSTANCIA =
                new ConfiguracionApp(leerPorDefecto(), rutaArchivoExterno(), System.getProperties());
    }
}
