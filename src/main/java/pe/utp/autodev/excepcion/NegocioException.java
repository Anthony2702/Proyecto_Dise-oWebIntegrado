package pe.utp.autodev.excepcion;

/**
 * Error de una regla de negocio. Su mensaje esta pensado para mostrarse al usuario
 * (no contiene detalles tecnicos).
 */
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param mensaje explicacion para el usuario
     */
    public NegocioException(String mensaje) {
        super(mensaje);
    }

    /**
     * @param mensaje explicacion para el usuario
     * @param causa excepcion tecnica original (solo para el log)
     */
    public NegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
