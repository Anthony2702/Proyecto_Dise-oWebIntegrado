package pe.utp.autodev.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.entidad.Pago;

/** Acceso a datos de pagos. */
public interface PagoDAO extends GenericDAO<Pago, Integer> {

    /**
     * @param desde fecha inicial (inclusive)
     * @param hasta fecha final (inclusive)
     * @return suma de los pagos del periodo; cero si no hay pagos
     */
    BigDecimal sumarEntre(LocalDate desde, LocalDate hasta);

    /**
     * @param idLicencia licencia
     * @return pagos de esa licencia por fecha
     */
    List<Pago> listarPorLicencia(Integer idLicencia);
}
