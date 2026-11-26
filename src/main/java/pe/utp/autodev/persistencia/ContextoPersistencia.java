package pe.utp.autodev.persistencia;

import jakarta.persistence.EntityManager;

/**
 * Guarda el {@link EntityManager} de la unidad de trabajo en curso para el hilo actual.
 *
 * <p>Los DAO lo consultan con {@link #actual()} y asi todas las operaciones de un mismo
 * caso de uso comparten la misma transaccion.</p>
 */
public final class ContextoPersistencia {

    private static final ThreadLocal<EntityManager> ACTUAL = new ThreadLocal<>();

    private ContextoPersistencia() {
    }

    /**
     * @return el EntityManager abierto para este hilo
     * @throws IllegalStateException si se llama fuera de una unidad de trabajo
     */
    public static EntityManager actual() {
        EntityManager em = ACTUAL.get();
        if (em == null) {
            throw new IllegalStateException(
                    "No hay una unidad de trabajo activa. Use UnidadDeTrabajo.ejecutar(...)");
        }
        return em;
    }

    /** @return {@code true} si este hilo ya esta dentro de una unidad de trabajo */
    public static boolean hayActivo() {
        return ACTUAL.get() != null;
    }

    static void abrir(EntityManager em) {
        ACTUAL.set(em);
    }

    static void cerrar() {
        ACTUAL.remove();
    }
}
