package pe.utp.autodev.dao.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;

/** DAO de licencias con JPA: listados, conteos y cambio a VENCIDA. */
@ApplicationScoped
public class LicenciaJpaDAO extends GenericJpaDAO<Licencia, Integer> implements LicenciaDAO {

    /**
     * Consulta base que llena directamente un LicenciaDTO (proyeccion con "select new"):
     * une la licencia con su cliente y su producto en una sola consulta.
     */
    private static final String SELECT_DETALLE =
            "select new pe.utp.autodev.dto.LicenciaDTO("
            + "l.id, c.ruc, c.razonSocial, c.contacto, p.nombre, "
            + "l.fechaInicio, l.fechaFin, l.montoContrato, l.estado) "
            + "from Licencia l join l.cliente c join l.producto p ";

    /** Constructor que usa CDI. */
    public LicenciaJpaDAO() {
        super(Licencia.class);
    }

    /** Constructor para pruebas. @param emf fabrica de EntityManager */
    public LicenciaJpaDAO(EntityManagerFactory emf) {
        super(Licencia.class, emf);
    }

    @Override
    public List<LicenciaDTO> listarDetalle() {
        return consultar(em -> em.createQuery(SELECT_DETALLE + "order by l.id", LicenciaDTO.class)
                .getResultList());
    }

    @Override
    public List<LicenciaDTO> listarQueVencenHasta(LocalDate limite) {
        return consultar(em -> em.createQuery(SELECT_DETALLE
                        + "where l.estado <> :anulada and l.fechaFin <= :limite order by l.fechaFin, l.id",
                        LicenciaDTO.class)
                .setParameter("anulada", EstadoLicencia.ANULADA)
                .setParameter("limite", limite)
                .getResultList());
    }

    @Override
    public long contarPorEstado(EstadoLicencia estado) {
        return consultar(em -> em.createQuery("select count(l) from Licencia l where l.estado = :estado", Long.class)
                .setParameter("estado", estado)
                .getSingleResult());
    }

    @Override
    public long contarVigentesQueVencenEntre(LocalDate desde, LocalDate hasta) {
        return consultar(em -> em.createQuery("select count(l) from Licencia l "
                        + "where l.estado = :vigente and l.fechaFin between :desde and :hasta", Long.class)
                .setParameter("vigente", EstadoLicencia.VIGENTE)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getSingleResult());
    }

    @Override
    public int marcarVencidas(LocalDate hoy) {
        return enTransaccion(em -> em.createQuery("update Licencia l set l.estado = :vencida "
                        + "where l.estado = :vigente and l.fechaFin < :hoy")
                .setParameter("vencida", EstadoLicencia.VENCIDA)
                .setParameter("vigente", EstadoLicencia.VIGENTE)
                .setParameter("hoy", hoy)
                .executeUpdate());
    }

    @Override
    public boolean existeVigente(Integer idCliente, Integer idProducto) {
        return consultar(em -> em.createQuery("select count(l) from Licencia l where l.cliente.id = :cliente "
                        + "and l.producto.id = :producto and l.estado = :vigente", Long.class)
                .setParameter("cliente", idCliente)
                .setParameter("producto", idProducto)
                .setParameter("vigente", EstadoLicencia.VIGENTE)
                .getSingleResult() > 0);
    }
}
