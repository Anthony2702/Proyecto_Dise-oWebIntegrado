package pe.utp.autodev.dao.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;
import pe.utp.autodev.entidad.MedioPago;
import pe.utp.autodev.entidad.Pago;
import pe.utp.autodev.entidad.Producto;
import pe.utp.autodev.entidad.Rol;
import pe.utp.autodev.entidad.Usuario;
import pe.utp.autodev.persistencia.BaseDatosPrueba;
import pe.utp.autodev.persistencia.ContextoPersistencia;
import pe.utp.autodev.persistencia.UnidadDeTrabajo;
import pe.utp.autodev.persistencia.UnidadDeTrabajoJpa;

class PagoYUsuarioJpaDAOTest {

    private static EntityManagerFactory emf;
    private static UnidadDeTrabajo uow;

    @BeforeAll
    static void iniciar() {
        emf = BaseDatosPrueba.crear();
        uow = new UnidadDeTrabajoJpa(emf);
        uow.ejecutarSinResultado(() -> {
            EntityManager em = ContextoPersistencia.actual();
            Cliente c = BaseDatosPrueba.cliente("20512345678", "Perez SAC");
            Producto p = BaseDatosPrueba.producto("AUTOSIRE", "1200.00");
            em.persist(c);
            em.persist(p);
            Licencia l = BaseDatosPrueba.licencia(c, p, LocalDate.of(2026, 2, 1), EstadoLicencia.VIGENTE);
            em.persist(l);
            em.persist(pago(l, "1200.00", LocalDate.of(2026, 2, 1)));
            em.persist(pago(l, "300.50", LocalDate.of(2026, 11, 20)));
            em.persist(pago(l, "999.00", LocalDate.of(2025, 12, 31)));

            Usuario u = new Usuario();
            u.setNombres("Admin");
            u.setCorreo("admin@autodev.pe");
            u.setClave("$2a$10$abcdefghijklmnopqrstuuXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX");
            u.setRol(Rol.ADMINISTRADOR);
            u.setFechaRegistro(LocalDate.of(2026, 1, 1));
            em.persist(u);
        });
    }

    @AfterAll
    static void cerrar() {
        emf.close();
    }

    private static Pago pago(Licencia l, String monto, LocalDate fecha) {
        Pago p = new Pago();
        p.setLicencia(l);
        p.setMonto(new BigDecimal(monto));
        p.setFechaPago(fecha);
        p.setMedioPago(MedioPago.TRANSFERENCIA);
        p.setNroOperacion("OP-" + fecha);
        return p;
    }

    @Test
    void sumaSoloLosPagosDelPeriodo() {
        BigDecimal total = uow.consultar(() -> new PagoJpaDAO()
                .sumarEntre(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        assertEquals(new BigDecimal("1500.50"), total.setScale(2));
    }

    @Test
    void devuelveCeroSiNoHayPagosEnElPeriodo() {
        BigDecimal total = uow.consultar(() -> new PagoJpaDAO()
                .sumarEntre(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31)));
        assertEquals(0, total.signum());
    }

    @Test
    void buscaUsuarioPorCorreoSinDistinguirMayusculas() {
        assertTrue(uow.consultar(() -> new UsuarioJpaDAO().buscarPorCorreo("ADMIN@AutoDev.pe")).isPresent());
    }
}
