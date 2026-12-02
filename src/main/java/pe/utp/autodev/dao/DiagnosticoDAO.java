package pe.utp.autodev.dao;

/** Acceso a datos para la pagina de diagnostico: comprueba la conexion con MySQL. */
public interface DiagnosticoDAO {

    /** @return la version de MySQL, o null si no hay conexion */
    String obtenerVersionBaseDatos();
}
