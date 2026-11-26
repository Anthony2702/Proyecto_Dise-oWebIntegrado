package pe.utp.autodev.dao.jpa;

import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.dao.LicenciaDAO;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;

/** Implementacion JPA de {@link LicenciaDAO}. */
public class LicenciaJpaDAO extends GenericJpaDAO<Licencia, Integer> implements LicenciaDAO {

    /** Proyeccion comun: llena {@link LicenciaDTO} en una sola consulta con los JOIN. */
    private static final String SELECT_DETALLE =
            "select new pe.utp.autodev.dto.LicenciaDTO("
            + "l.id, c.ruc, c.razonSocial, c.contacto, p.nombre, "
            + "l.fechaInicio, l.fechaFin, l.montoContrato, l.estado) "
            + "from Licencia l join l.cliente c join l.producto p ";

    public LicenciaJpaDAO() {
        super(Licencia.class);
    }

    @Override
    public List<LicenciaDTO> listarDetalle() {
        return em().createQuery(SELECT_DETALLE + "order by l.id", LicenciaDTO.class).getResultList();
    }

    @Override
    public List<LicenciaDTO> listarQueVencenHasta(LocalDate limite) {
        return em().createQuery(SELECT_DETALLE
                        + "where l.estado <> :anulada and l.fechaFin <= :limite order by l.fechaFin, l.id",
                        LicenciaDTO.class)
                .setParameter("anulada", EstadoLicencia.ANULADA)
                .setParameter("limite", limite)
                .getResultList();
    }

    @Override
    public long contarPorEstado(EstadoLicencia estado) {
        return em().createQuery("select count(l) from Licencia l where l.estado = :estado", Long.class)
                .setParameter("estado", estado)
                .getSingleResult();
    }

    @Override
    public long contarVigentesQueVencenEntre(LocalDate desde, LocalDate hasta) {
        return em().createQuery("select count(l) from Licencia l "
                        + "where l.estado = :vigente and l.fechaFin between :desde and :hasta", Long.class)
                .setParameter("vigente", EstadoLicencia.VIGENTE)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getSingleResult();
    }

    @Override
    public int marcarVencidas(LocalDate hoy) {
        return em().createQuery("update Licencia l set l.estado = :vencida "
                        + "where l.estado = :vigente and l.fechaFin < :hoy")
                .setParameter("vencida", EstadoLicencia.VENCIDA)
                .setParameter("vigente", EstadoLicencia.VIGENTE)
                .setParameter("hoy", hoy)
                .executeUpdate();
    }

    @Override
    public boolean existeVigente(Integer idCliente, Integer idProducto) {
        return em().createQuery("select count(l) from Licencia l where l.cliente.id = :cliente "
                        + "and l.producto.id = :producto and l.estado = :vigente", Long.class)
                .setParameter("cliente", idCliente)
                .setParameter("producto", idProducto)
                .setParameter("vigente", EstadoLicencia.VIGENTE)
                .getSingleResult() > 0;
    }
}
