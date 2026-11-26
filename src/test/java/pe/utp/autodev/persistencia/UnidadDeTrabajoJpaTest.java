package pe.utp.autodev.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pe.utp.autodev.entidad.Cliente;

class UnidadDeTrabajoJpaTest {

    private static EntityManagerFactory emf;
    private static UnidadDeTrabajo uow;

    @BeforeAll
    static void iniciar() {
        emf = BaseDatosPrueba.crear();
        uow = new UnidadDeTrabajoJpa(emf);
    }

    @AfterAll
    static void cerrar() {
        emf.close();
    }

    private long contarClientes() {
        return uow.consultar(() -> ContextoPersistencia.actual()
                .createQuery("select count(c) from Cliente c", Long.class).getSingleResult());
    }

    @Test
    void confirmaLosCambiosSiNoHayErrores() {
        long antes = contarClientes();
        uow.ejecutarSinResultado(() ->
                ContextoPersistencia.actual().persist(BaseDatosPrueba.cliente("20100000001", "Uno SAC")));
        assertEquals(antes + 1, contarClientes());
    }

    @Test
    void reviertePorCompletoSiOcurreUnError() {
        long antes = contarClientes();
        assertThrows(IllegalStateException.class, () -> uow.ejecutarSinResultado(() -> {
            ContextoPersistencia.actual().persist(BaseDatosPrueba.cliente("20100000002", "Dos SAC"));
            throw new IllegalStateException("falla a mitad del caso de uso");
        }));
        assertEquals(antes, contarClientes());
    }

    @Test
    void unaUnidadAnidadaReutilizaElMismoEntityManager() {
        uow.ejecutarSinResultado(() -> {
            EntityManager externo = ContextoPersistencia.actual();
            EntityManager interno = uow.ejecutar(ContextoPersistencia::actual);
            assertSame(externo, interno);
        });
    }

    @Test
    void liberaElContextoAlTerminar() {
        uow.consultar(() -> ContextoPersistencia.actual().find(Cliente.class, 1));
        assertFalse(ContextoPersistencia.hayActivo());
        assertThrows(IllegalStateException.class, ContextoPersistencia::actual);
    }
}
