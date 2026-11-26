package pe.utp.autodev.dao.jpa;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import pe.utp.autodev.dao.GenericDAO;
import pe.utp.autodev.persistencia.ContextoPersistencia;

/**
 * Implementacion JPA de las operaciones comunes de {@link GenericDAO}.
 *
 * <p>Toma el {@link EntityManager} de la unidad de trabajo en curso, por lo que debe
 * usarse dentro de {@code UnidadDeTrabajo.ejecutar(...)} o {@code consultar(...)}.</p>
 *
 * @param <T> tipo de la entidad
 * @param <ID> tipo de la clave primaria
 */
public abstract class GenericJpaDAO<T, ID> implements GenericDAO<T, ID> {

    private final Class<T> tipo;

    /**
     * @param tipo clase de la entidad que administra este DAO
     */
    protected GenericJpaDAO(Class<T> tipo) {
        this.tipo = tipo;
    }

    /** @return EntityManager de la unidad de trabajo actual */
    protected EntityManager em() {
        return ContextoPersistencia.actual();
    }

    @Override
    public Optional<T> buscarPorId(ID id) {
        return Optional.ofNullable(em().find(tipo, id));
    }

    @Override
    public List<T> listarTodos() {
        return em().createQuery("select e from " + tipo.getSimpleName() + " e", tipo).getResultList();
    }

    @Override
    public T guardar(T entidad) {
        em().persist(entidad);
        return entidad;
    }

    @Override
    public T actualizar(T entidad) {
        return em().merge(entidad);
    }

    @Override
    public long contar() {
        return em().createQuery("select count(e) from " + tipo.getSimpleName() + " e", Long.class)
                .getSingleResult();
    }
}
