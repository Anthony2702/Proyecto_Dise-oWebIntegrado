package pe.utp.autodev.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import pe.utp.autodev.config.ConfiguracionApp;

/**
 * Conexion JDBC directa a MySQL.
 *
 * <p>Los datos de conexion se leen de {@link ConfiguracionApp}, por lo que se pueden
 * cambiar sin recompilar.</p>
 *
 * @author Anthony Flores
 */
public final class ConexionBD {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private ConexionBD() {
    }

    /**
     * Abre una nueva conexion con los datos de la configuracion.
     *
     * @return conexion abierta; quien la usa debe cerrarla
     * @throws SQLException si no se puede conectar
     */
    public static Connection obtener() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException ex) {
            throw new SQLException("No se encontro el driver MySQL Connector/J", ex);
        }
        ConfiguracionApp cfg = ConfiguracionApp.getInstancia();
        return DriverManager.getConnection(
                cfg.obtener("autodev.db.url"),
                cfg.obtener("autodev.db.usuario"),
                cfg.obtener("autodev.db.clave", ""));
    }
}
