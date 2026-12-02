package pe.utp.autodev.dao.jpa;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import pe.utp.autodev.dao.GenericDAO;

/**
 * Clase base de los DAO con JPA (patron DAO generico).
 *
 * Tiene las operaciones que se repiten en todas las tablas: buscar por id, listar,
 * guardar, actualizar y contar. Cada DAO hijo solo agrega sus consultas propias.
 *
 * Cada operacion abre un EntityManager, hace su trabajo y lo cierra.
 * Las que cambian datos usan una transaccion: si todo sale bien se confirma (commit)
 * y si ocurre un error se deshace (rollback).
 *
 * @param <T> entidad (Cliente, Licencia...)
 * @param <ID> tipo de la clave primaria
 */
public abstract class GenericJpaDAO<T, ID> implements GenericDAO<T, ID> {

    private final Class<T> tipo;

    /** Fabrica de EntityManager. La inyecta CDI (ver config/Recursos). */
    @Inject
    protected EntityManagerFactory emf;

    /**
     * Constructor que usa CDI.
     *
     * @param tipo clase de la entidad
     */
    protected GenericJpaDAO(Class<T> tipo) {
        this.tipo = tipo;
    }

    /**
     * Constructor para las pruebas: recibe la fabrica de una base H2 en memoria.
     *
     * @param tipo clase de la entidad
     * @param emf fabrica de EntityManager
     */
    protected GenericJpaDAO(Class<T> tipo, EntityManagerFactory emf) {
        this.tipo = tipo;
        this.emf = emf;
    }

    /**
     * Ejecuta una consulta de solo lectura y cierra el EntityManager.
     *
     * @param consulta lo que se hace con el EntityManager
     * @param <R> tipo del resultado
     * @return resultado de la consulta
     */
    protected <R> R consultar(Function<EntityManager, R> consulta) {
        EntityManager em = emf.createEntityManager();
        try {
            return consulta.apply(em);
        } finally {
            em.close();
        }
    }

    /**
     * Ejecuta un cambio dentro de una transaccion: commit si sale bien, rollback si falla.
     *
     * @param cambio lo que se hace con el EntityManager
     * @param <R> tipo del resultado
     * @return resultado del cambio
     */
    protected <R> R enTransaccion(Function<EntityManager, R> cambio) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = cambio.apply(em);
            tx.commit();
            return resultado;
        } catch (RuntimeException ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<T> buscarPorId(ID id) {
        return consultar(em -> Optional.ofNullable(em.find(tipo, id)));
    }

    @Override
    public List<T> listarTodos() {
        return consultar(em -> em.createQuery("select e from " + tipo.getSimpleName() + " e", tipo)
                .getResultList());
    }

    @Override
    public T guardar(T entidad) {
        return enTransaccion(em -> {
            em.persist(entidad);
            return entidad;
        });
    }

    @Override
    public T actualizar(T entidad) {
        return enTransaccion(em -> em.merge(entidad));
    }

    @Override
    public long contar() {
        return consultar(em -> em.createQuery("select count(e) from " + tipo.getSimpleName() + " e", Long.class)
                .getSingleResult());
    }
}
