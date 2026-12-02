package pe.utp.autodev.dao.jpa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

/** Pruebas de los DAO de pagos y usuarios contra una base H2 en memoria. */
class PagoYUsuarioJpaDAOTest {

    private static EntityManagerFactory emf;

    @BeforeAll
    static void iniciar() {
        emf = BaseDatosPrueba.crear();
        Cliente c = new ClienteJpaDAO(emf).guardar(BaseDatosPrueba.cliente("20512345678", "Perez SAC"));
        Producto p = new ProductoJpaDAO(emf).guardar(BaseDatosPrueba.producto("AUTOSIRE", "1200.00"));
        Licencia l = new LicenciaJpaDAO(emf).guardar(
                BaseDatosPrueba.licencia(c, p, LocalDate.of(2026, 2, 1), EstadoLicencia.VIGENTE));
        PagoJpaDAO pagos = new PagoJpaDAO(emf);
        pagos.guardar(pago(l, "1200.00", LocalDate.of(2026, 2, 1)));
        pagos.guardar(pago(l, "300.50", LocalDate.of(2026, 11, 20)));
        pagos.guardar(pago(l, "999.00", LocalDate.of(2025, 12, 31)));

        Usuario u = new Usuario();
        u.setNombres("Admin");
        u.setCorreo("admin@autodev.pe");
        u.setClave("$2a$10$resumenDePruebaNoUsado..........................");
        u.setRol(Rol.ADMINISTRADOR);
        u.setFechaRegistro(LocalDate.of(2026, 1, 1));
        new UsuarioJpaDAO(emf).guardar(u);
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
    void sumaSoloLosPagosDelAnio() {
        BigDecimal total = new PagoJpaDAO(emf).sumarEntre(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertEquals(0, new BigDecimal("1500.50").compareTo(total));
    }

    @Test
    void sinPagosDevuelveCero() {
        BigDecimal total = new PagoJpaDAO(emf).sumarEntre(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31));
        assertEquals(0, total.signum());
    }

    @Test
    void buscaUsuarioPorCorreoSinImportarMayusculas() {
        assertTrue(new UsuarioJpaDAO(emf).buscarPorCorreo("ADMIN@AutoDev.pe").isPresent());
    }
}
