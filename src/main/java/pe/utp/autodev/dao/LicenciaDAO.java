package pe.utp.autodev.dao;

import java.time.LocalDate;
import java.util.List;
import pe.utp.autodev.dto.LicenciaDTO;
import pe.utp.autodev.entidad.EstadoLicencia;
import pe.utp.autodev.entidad.Licencia;

/** Acceso a datos de licencias. */
public interface LicenciaDAO extends GenericDAO<Licencia, Integer> {

    /** @return todas las licencias con datos de cliente y producto, por id */
    List<LicenciaDTO> listarDetalle();

    /**
     * Licencias no anuladas cuya fecha de fin es menor o igual al limite.
     *
     * @param limite fecha tope
     * @return licencias ordenadas por fecha de fin
     */
    List<LicenciaDTO> listarQueVencenHasta(LocalDate limite);

    /**
     * @param estado estado buscado
     * @return cantidad de licencias en ese estado
     */
    long contarPorEstado(EstadoLicencia estado);

    /**
     * Licencias vigentes cuyo fin esta entre dos fechas (inclusive).
     *
     * @param desde fecha inicial
     * @param hasta fecha final
     * @return cantidad encontrada
     */
    long contarVigentesQueVencenEntre(LocalDate desde, LocalDate hasta);

    /**
     * Cambia a VENCIDA las licencias vigentes cuya fecha de fin ya paso.
     *
     * @param hoy fecha de referencia
     * @return cantidad de licencias actualizadas
     */
    int marcarVencidas(LocalDate hoy);

    /**
     * @param idCliente cliente
     * @param idProducto producto
     * @return {@code true} si el cliente ya tiene una licencia vigente de ese producto
     */
    boolean existeVigente(Integer idCliente, Integer idProducto);
}
