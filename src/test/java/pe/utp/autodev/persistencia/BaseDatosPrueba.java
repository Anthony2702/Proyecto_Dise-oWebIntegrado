package pe.utp.autodev.persistencia;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;
import pe.utp.autodev.entidad.Producto;

/**
 * Crea la misma unidad de persistencia de produccion, pero sobre H2 en memoria
 * (modo MySQL) y con el esquema generado desde las entidades.
 */
public final class BaseDatosPrueba {

    private BaseDatosPrueba() {
    }

    public static EntityManagerFactory crear() {
        Map<String, Object> p = new HashMap<>();
        p.put("jakarta.persistence.jdbc.driver", "org.h2.Driver");
        p.put("jakarta.persistence.jdbc.url",
              "jdbc:h2:mem:autodev-" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        p.put("jakarta.persistence.jdbc.user", "sa");
        p.put("jakarta.persistence.jdbc.password", "");
        p.put("hibernate.hbm2ddl.auto", "create-drop");
        p.put("hibernate.hikari.maximumPoolSize", "2");
        p.put("hibernate.hikari.minimumIdle", "1");
        return Persistence.createEntityManagerFactory(FabricaEntityManager.UNIDAD, p);
    }

    /** Ejecuta un JPQL de cambio (por ejemplo "delete from Cliente") para limpiar la base. */
    public static void ejecutar(EntityManagerFactory emf, String... jpql) {
        jakarta.persistence.EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        for (String sentencia : jpql) {
            em.createQuery(sentencia).executeUpdate();
        }
        em.getTransaction().commit();
        em.close();
    }

    public static Cliente cliente(String ruc, String razonSocial) {
        Cliente c = new Cliente();
        c.setRuc(ruc);
        c.setRazonSocial(razonSocial);
        c.setContacto("Contacto " + razonSocial);
        c.setCorreo("contacto@" + ruc + ".pe");
        c.setTelefono("999888777");
        c.setFechaRegistro(LocalDate.of(2026, 1, 10));
        return c;
    }

    public static Producto producto(String codigo, String precio) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre("Producto " + codigo);
        p.setDescripcion("Descripcion de " + codigo);
        p.setPrecioAnual(new BigDecimal(precio));
        return p;
    }

    public static Licencia licencia(Cliente c, Producto p, LocalDate inicio, EstadoLicencia estado) {
        Licencia l = new Licencia();
        l.setCliente(c);
        l.setProducto(p);
        l.setFechaInicio(inicio);
        l.setFechaFin(inicio.plusYears(1));
        l.setMontoContrato(p.getPrecioAnual());
        l.setEstado(estado);
        return l;
    }
}
