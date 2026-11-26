package pe.utp.autodev.dao.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.utp.autodev.dao.ClienteDAO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.persistencia.BaseDatosPrueba;
import pe.utp.autodev.persistencia.ContextoPersistencia;
import pe.utp.autodev.persistencia.UnidadDeTrabajo;
import pe.utp.autodev.persistencia.UnidadDeTrabajoJpa;

class ClienteJpaDAOTest {

    private static EntityManagerFactory emf;
    private static UnidadDeTrabajo uow;
    private final ClienteDAO dao = new ClienteJpaDAO();

    @BeforeAll
    static void iniciar() {
        emf = BaseDatosPrueba.crear();
        uow = new UnidadDeTrabajoJpa(emf);
    }

    @AfterAll
    static void cerrar() {
        emf.close();
    }

    @BeforeEach
    void limpiar() {
        uow.ejecutarSinResultado(() ->
                ContextoPersistencia.actual().createQuery("delete from Cliente").executeUpdate());
    }

    @Test
    void guardarAsignaUnId() {
        Cliente c = uow.ejecutar(() -> dao.guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC")));
        assertNotNull(c.getId());
        assertEquals(EstadoRegistro.ACTIVO, c.getEstado());
    }

    @Test
    void buscaPorRucYDetectaDuplicados() {
        uow.ejecutar(() -> dao.guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC")));

        assertTrue(uow.consultar(() -> dao.buscarPorRuc("20512345678")).isPresent());
        assertTrue(uow.consultar(() -> dao.existeRuc("20512345678")));
        assertFalse(uow.consultar(() -> dao.existeRuc("20999999999")));
    }

    @Test
    void listaSoloActivosOrdenadosPorRazonSocial() {
        uow.ejecutarSinResultado(() -> {
            dao.guardar(BaseDatosPrueba.cliente("20000000003", "Zeta SAC"));
            dao.guardar(BaseDatosPrueba.cliente("20000000001", "Alfa SAC"));
            Cliente inactivo = BaseDatosPrueba.cliente("20000000002", "Beta SAC");
            inactivo.setEstado(EstadoRegistro.INACTIVO);
            dao.guardar(inactivo);
        });

        List<Cliente> activos = uow.consultar(dao::listarActivos);

        assertEquals(List.of("Alfa SAC", "Zeta SAC"),
                activos.stream().map(Cliente::getRazonSocial).toList());
        assertEquals(2, uow.consultar(dao::contarActivos));
        assertEquals(3, uow.consultar(dao::contar));
    }

    @Test
    void actualizaLosDatosDeUnCliente() {
        Cliente c = uow.ejecutar(() -> dao.guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC")));
        c.setTelefono("911222333");

        uow.ejecutar(() -> dao.actualizar(c));

        assertEquals("911222333",
                uow.consultar(() -> dao.buscarPorId(c.getId()).orElseThrow().getTelefono()));
    }
}
