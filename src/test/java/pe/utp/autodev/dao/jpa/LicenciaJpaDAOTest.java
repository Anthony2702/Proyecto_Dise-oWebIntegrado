package pe.utp.autodev.dao.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;
import pe.utp.autodev.entidad.Producto;
import pe.utp.autodev.persistencia.BaseDatosPrueba;
import pe.utp.autodev.persistencia.ContextoPersistencia;
import pe.utp.autodev.persistencia.UnidadDeTrabajo;
import pe.utp.autodev.persistencia.UnidadDeTrabajoJpa;

class LicenciaJpaDAOTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 26);

    private static EntityManagerFactory emf;
    private static UnidadDeTrabajo uow;
    private final LicenciaDAO dao = new LicenciaJpaDAO();

    private Cliente cliente;
    private Producto sire;
    private Producto guias;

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
    void preparar() {
        uow.ejecutarSinResultado(() -> {
            EntityManager em = ContextoPersistencia.actual();
            em.createQuery("delete from Licencia").executeUpdate();
            em.createQuery("delete from Cliente").executeUpdate();
            em.createQuery("delete from Producto").executeUpdate();
            cliente = BaseDatosPrueba.cliente("20512345678", "Perez SAC");
            sire = BaseDatosPrueba.producto("AUTOSIRE", "1200.00");
            guias = BaseDatosPrueba.producto("AUTOGUIAS", "950.00");
            em.persist(cliente);
            em.persist(sire);
            em.persist(guias);
        });
    }

    /** Guarda una licencia cuya fecha de fin es HOY + diasHastaFin. */
    private Licencia guardar(Producto p, long diasHastaFin, EstadoLicencia estado) {
        LocalDate inicio = HOY.plusDays(diasHastaFin).minusYears(1);
        return uow.ejecutar(() -> dao.guardar(BaseDatosPrueba.licencia(cliente, p, inicio, estado)));
    }

    @Test
    void elDetalleIncluyeLosDatosDelClienteYDelProducto() {
        guardar(sire, 100, EstadoLicencia.VIGENTE);

        List<LicenciaDTO> detalle = uow.consultar(dao::listarDetalle);

        assertEquals(1, detalle.size());
        LicenciaDTO d = detalle.get(0);
        assertEquals("20512345678", d.getRuc());
        assertEquals("Perez SAC", d.getRazonSocial());
        assertEquals("Producto AUTOSIRE", d.getProducto());
        assertEquals(0, d.getMontoContrato().compareTo(sire.getPrecioAnual()));
    }

    @Test
    void listaLasQueVencenHastaLaFechaSinIncluirAnuladasYOrdenadas() {
        guardar(sire, 20, EstadoLicencia.VIGENTE);
        guardar(guias, -5, EstadoLicencia.VENCIDA);
        guardar(sire, 10, EstadoLicencia.ANULADA);
        guardar(guias, 90, EstadoLicencia.VIGENTE);

        List<LicenciaDTO> lista = uow.consultar(() -> dao.listarQueVencenHasta(HOY.plusDays(30)));

        assertEquals(List.of(HOY.minusDays(5), HOY.plusDays(20)),
                lista.stream().map(LicenciaDTO::getFechaFin).toList());
    }

    @Test
    void cuentaPorEstadoYLasVigentesPorVencer() {
        guardar(sire, 15, EstadoLicencia.VIGENTE);
        guardar(guias, 45, EstadoLicencia.VIGENTE);
        guardar(sire, -3, EstadoLicencia.VENCIDA);

        assertEquals(2, uow.consultar(() -> dao.contarPorEstado(EstadoLicencia.VIGENTE)));
        assertEquals(1, uow.consultar(() -> dao.contarVigentesQueVencenEntre(HOY, HOY.plusDays(30))));
    }

    @Test
    void marcaComoVencidasSoloLasVigentesConFechaPasada() {
        Licencia pasada = guardar(sire, -1, EstadoLicencia.VIGENTE);
        Licencia venceHoy = guardar(guias, 0, EstadoLicencia.VIGENTE);
        Licencia anulada = guardar(guias, -10, EstadoLicencia.ANULADA);

        int cambiadas = uow.ejecutar(() -> dao.marcarVencidas(HOY));

        assertEquals(1, cambiadas);
        assertEquals(EstadoLicencia.VENCIDA, estadoDe(pasada));
        assertEquals(EstadoLicencia.VIGENTE, estadoDe(venceHoy));
        assertEquals(EstadoLicencia.ANULADA, estadoDe(anulada));
    }

    @Test
    void detectaSiElClienteYaTieneUnaLicenciaVigenteDelProducto() {
        guardar(sire, 100, EstadoLicencia.VIGENTE);
        guardar(guias, -20, EstadoLicencia.VENCIDA);

        assertTrue(uow.consultar(() -> dao.existeVigente(cliente.getId(), sire.getId())));
        assertFalse(uow.consultar(() -> dao.existeVigente(cliente.getId(), guias.getId())));
    }

    private EstadoLicencia estadoDe(Licencia l) {
        return uow.consultar(() -> dao.buscarPorId(l.getId()).orElseThrow().getEstado());
    }
}
