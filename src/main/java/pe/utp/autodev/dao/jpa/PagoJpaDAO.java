package pe.utp.autodev.dao.jpa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.dao.PagoDAO;
import pe.utp.autodev.entidad.Pago;

/** Implementacion JPA de {@link PagoDAO}. */
public class PagoJpaDAO extends GenericJpaDAO<Pago, Integer> implements PagoDAO {

    public PagoJpaDAO() {
        super(Pago.class);
    }

    @Override
    public BigDecimal sumarEntre(LocalDate desde, LocalDate hasta) {
        BigDecimal total = em().createQuery(
                        "select sum(p.monto) from Pago p where p.fechaPago between :desde and :hasta", BigDecimal.class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getSingleResult();
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    public List<Pago> listarPorLicencia(Integer idLicencia) {
        return em().createQuery(
                        "select p from Pago p where p.licencia.id = :licencia order by p.fechaPago", Pago.class)
                .setParameter("licencia", idLicencia)
                .getResultList();
    }
}
