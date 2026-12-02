package pe.utp.autodev.dao;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones basicas de acceso a datos comunes a todas las entidades (patron DAO generico).
 *
 * @param <T> tipo de la entidad
 * @param <ID> tipo de la clave primaria
 */
public interface GenericDAO<T, ID> {

    /**
     * @param id clave primaria
     * @return la entidad si existe
     */
    Optional<T> buscarPorId(ID id);

    /** @return todas las filas de la tabla */
    List<T> listarTodos();

    /**
     * Inserta una entidad nueva.
     *
     * @param entidad entidad sin id
     * @return la misma entidad con su id generado
     */
    T guardar(T entidad);

    /**
     * Actualiza una entidad existente.
     *
     * @param entidad entidad con id
     * @return la entidad administrada
     */
    T actualizar(T entidad);

    /** @return cantidad de filas */
    long contar();
}
