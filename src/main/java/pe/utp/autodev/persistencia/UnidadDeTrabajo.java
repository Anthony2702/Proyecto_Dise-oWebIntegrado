package pe.utp.autodev.persistencia;

import java.util.function.Supplier;

/**
 * Patron Unit of Work: agrupa las operaciones de un caso de uso en una sola transaccion.
 *
 * <p>Si el trabajo termina sin errores se confirma (commit); si lanza una excepcion
 * se deshace todo (rollback).</p>
 */
public interface UnidadDeTrabajo {

    /**
     * Ejecuta el trabajo dentro de una transaccion.
     *
     * @param trabajo operaciones a realizar
     * @param <R> tipo del resultado
     * @return resultado del trabajo
     */
    <R> R ejecutar(Supplier<R> trabajo);

    /**
     * Ejecuta un trabajo que no devuelve resultado dentro de una transaccion.
     *
     * @param trabajo operaciones a realizar
     */
    default void ejecutarSinResultado(Runnable trabajo) {
        ejecutar(() -> {
            trabajo.run();
            return null;
        });
    }

    /**
     * Ejecuta una consulta de solo lectura.
     *
     * @param consulta operaciones de lectura
     * @param <R> tipo del resultado
     * @return resultado de la consulta
     */
    <R> R consultar(Supplier<R> consulta);
}
