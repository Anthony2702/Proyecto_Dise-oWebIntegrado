package pe.utp.autodev.entidad;

/**
 * Estado logico de un registro maestro (usuario, cliente o producto).
 * En la base de datos se guarda como un caracter: {@code A} o {@code I}.
 */
public enum EstadoRegistro {

    /** Registro habilitado. */
    ACTIVO("A"),
    /** Registro dado de baja logica. */
    INACTIVO("I");

    private final String codigo;

    EstadoRegistro(String codigo) {
        this.codigo = codigo;
    }

    /** @return codigo de un caracter guardado en la base de datos */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Convierte el codigo de la base de datos en el enumerado.
     *
     * @param codigo {@code A} o {@code I}
     * @return estado correspondiente
     * @throws IllegalArgumentException si el codigo no es valido
     */
    public static EstadoRegistro desdeCodigo(String codigo) {
        for (EstadoRegistro e : values()) {
            if (e.codigo.equals(codigo)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Codigo de estado desconocido: " + codigo);
    }
}
