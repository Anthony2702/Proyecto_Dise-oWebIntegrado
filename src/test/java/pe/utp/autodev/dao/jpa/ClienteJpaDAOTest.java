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
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;
import pe.utp.autodev.persistencia.BaseDatosPrueba;

/** Pruebas del DAO de clientes contra una base H2 en memoria. */
class ClienteJpaDAOTest {

    private static EntityManagerFactory emf;
    private static ClienteJpaDAO dao;

    @BeforeAll
    static void iniciar() {
        emf = BaseDatosPrueba.crear();
        dao = new ClienteJpaDAO(emf);
    }

    @AfterAll
    static void cerrar() {
        emf.close();
    }

    @BeforeEach
    void limpiar() {
        BaseDatosPrueba.ejecutar(emf, "delete from Cliente");
    }

    @Test
    void guardarAsignaUnId() {
        Cliente c = dao.guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC"));
        assertNotNull(c.getId());
    }

    @Test
    void buscaPorRucYDetectaDuplicados() {
        dao.guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC"));

        assertTrue(dao.buscarPorRuc("20512345678").isPresent());
        assertTrue(dao.existeRuc("20512345678"));
        assertFalse(dao.existeRuc("20999999999"));
    }

    @Test
    void listaSoloLosActivosOrdenadosPorRazonSocial() {
        dao.guardar(BaseDatosPrueba.cliente("20000000003", "Zeta SAC"));
        dao.guardar(BaseDatosPrueba.cliente("20000000001", "Alfa SAC"));
        Cliente inactivo = BaseDatosPrueba.cliente("20000000002", "Beta SAC");
        inactivo.setEstado(EstadoRegistro.INACTIVO);
        dao.guardar(inactivo);

        List<String> nombres = dao.listarActivos().stream().map(Cliente::getRazonSocial).toList();

        assertEquals(List.of("Alfa SAC", "Zeta SAC"), nombres);
        assertEquals(2, dao.contarActivos());
        assertEquals(3, dao.contar());
    }

    @Test
    void actualizaLosDatosDeUnCliente() {
        Cliente c = dao.guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC"));
        c.setTelefono("911222333");

        dao.actualizar(c);

        assertEquals("911222333", dao.buscarPorId(c.getId()).orElseThrow().getTelefono());
    }
}
