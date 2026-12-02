package pe.utp.autodev.dao.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;
import pe.utp.autodev.entidad.Producto;
import pe.utp.autodev.persistencia.BaseDatosPrueba;

/** Pruebas del DAO de licencias contra una base H2 en memoria. */
class LicenciaJpaDAOTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 26);

    private static EntityManagerFactory emf;
    private static LicenciaJpaDAO dao;

    private Cliente cliente;
    private Producto sire;
    private Producto guias;

    @BeforeAll
    static void iniciar() {
        emf = BaseDatosPrueba.crear();
        dao = new LicenciaJpaDAO(emf);
    }

    @AfterAll
    static void cerrar() {
        emf.close();
    }

    @BeforeEach
    void preparar() {
        BaseDatosPrueba.ejecutar(emf, "delete from Licencia", "delete from Cliente", "delete from Producto");
        cliente = new ClienteJpaDAO(emf).guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC"));
        sire = new ProductoJpaDAO(emf).guardar(BaseDatosPrueba.producto("AUTOSIRE", "1200.00"));
        guias = new ProductoJpaDAO(emf).guardar(BaseDatosPrueba.producto("AUTOGUIAS", "950.00"));
    }

    /** Guarda una licencia que termina HOY + diasHastaFin. */
    private Licencia guardar(Producto p, long diasHastaFin, EstadoLicencia estado) {
        LocalDate inicio = HOY.plusDays(diasHastaFin).minusYears(1);
        return dao.guardar(BaseDatosPrueba.licencia(cliente, p, inicio, estado));
    }

    @Test
    void elDetalleTraeLosDatosDelClienteYDelProducto() {
        guardar(sire, 100, EstadoLicencia.VIGENTE);

        LicenciaDTO d = dao.listarDetalle().get(0);

        assertEquals("20512345678", d.getRuc());
        assertEquals("Perez SAC", d.getRazonSocial());
        assertEquals("Producto AUTOSIRE", d.getProducto());
    }

    @Test
    void listaLasQueVencenHastaUnaFechaSinLasAnuladas() {
        guardar(sire, 20, EstadoLicencia.VIGENTE);
        guardar(guias, -5, EstadoLicencia.VENCIDA);
        guardar(sire, 10, EstadoLicencia.ANULADA);
        guardar(guias, 90, EstadoLicencia.VIGENTE);

        List<LocalDate> fechas = dao.listarQueVencenHasta(HOY.plusDays(30)).stream()
                .map(LicenciaDTO::getFechaFin).toList();

        assertEquals(List.of(HOY.minusDays(5), HOY.plusDays(20)), fechas);
    }

    @Test
    void cuentaLasVigentesYLasQueVencenPronto() {
        guardar(sire, 15, EstadoLicencia.VIGENTE);
        guardar(guias, 45, EstadoLicencia.VIGENTE);
        guardar(sire, -3, EstadoLicencia.VENCIDA);

        assertEquals(2, dao.contarPorEstado(EstadoLicencia.VIGENTE));
        assertEquals(1, dao.contarVigentesQueVencenEntre(HOY, HOY.plusDays(30)));
    }

    @Test
    void marcaComoVencidasSoloLasVigentesConFechaPasada() {
        Licencia pasada = guardar(sire, -1, EstadoLicencia.VIGENTE);
        Licencia venceHoy = guardar(guias, 0, EstadoLicencia.VIGENTE);

        assertEquals(1, dao.marcarVencidas(HOY));
        assertEquals(EstadoLicencia.VENCIDA, dao.buscarPorId(pasada.getId()).orElseThrow().getEstado());
        assertEquals(EstadoLicencia.VIGENTE, dao.buscarPorId(venceHoy.getId()).orElseThrow().getEstado());
    }

    @Test
    void detectaSiElClienteYaTieneEseProductoVigente() {
        guardar(sire, 100, EstadoLicencia.VIGENTE);

        assertTrue(dao.existeVigente(cliente.getId(), sire.getId()));
        assertFalse(dao.existeVigente(cliente.getId(), guias.getId()));
    }
}
