package pe.utp.autodev.dao.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.dao.PagoDAO;
import pe.utp.autodev.entidad.Pago;

/** DAO de pagos con JPA: suma de lo recaudado y pagos de una licencia. */
@ApplicationScoped
public class PagoJpaDAO extends GenericJpaDAO<Pago, Integer> implements PagoDAO {

    /** Constructor que usa CDI. */
    public PagoJpaDAO() {
        super(Pago.class);
    }

    /** Constructor para pruebas. @param emf fabrica de EntityManager */
    public PagoJpaDAO(EntityManagerFactory emf) {
        super(Pago.class, emf);
    }

    @Override
    public BigDecimal sumarEntre(LocalDate desde, LocalDate hasta) {
        BigDecimal total = consultar(em -> em.createQuery(
                        "select sum(p.monto) from Pago p where p.fechaPago between :desde and :hasta", BigDecimal.class)
                .setParameter("desde", desde)
                .setParameter("hasta", hasta)
                .getSingleResult());
        return total == null ? BigDecimal.ZERO : total;
    }

    @Override
    public List<Pago> listarPorLicencia(Integer idLicencia) {
        return consultar(em -> em.createQuery(
                        "select p from Pago p where p.licencia.id = :licencia order by p.fechaPago", Pago.class)
                .setParameter("licencia", idLicencia)
                .getResultList());
    }
}
