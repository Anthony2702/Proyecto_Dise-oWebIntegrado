package pe.utp.autodev.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/** Indicadores del panel de control (RF04). */
public class IndicadoresDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private long totalClientes;
    private long licenciasVigentes;
    private long licenciasPorVencer;
    private BigDecimal recaudadoAnio = BigDecimal.ZERO;

    /** Constructor vacio requerido por JSF y JSON-B. */
    public IndicadoresDTO() {
    }

    /**
     * @param totalClientes clientes activos
     * @param licenciasVigentes licencias en estado VIGENTE
     * @param licenciasPorVencer vigentes que vencen dentro del plazo critico
     * @param recaudadoAnio suma de pagos del anio en curso
     */
    public IndicadoresDTO(long totalClientes, long licenciasVigentes, long licenciasPorVencer,
                          BigDecimal recaudadoAnio) {
        this.totalClientes = totalClientes;
        this.licenciasVigentes = licenciasVigentes;
        this.licenciasPorVencer = licenciasPorVencer;
        this.recaudadoAnio = recaudadoAnio;
    }

    public long getTotalClientes() { return totalClientes; }
    public void setTotalClientes(long totalClientes) { this.totalClientes = totalClientes; }

    public long getLicenciasVigentes() { return licenciasVigentes; }
    public void setLicenciasVigentes(long licenciasVigentes) { this.licenciasVigentes = licenciasVigentes; }

    public long getLicenciasPorVencer() { return licenciasPorVencer; }
    public void setLicenciasPorVencer(long licenciasPorVencer) { this.licenciasPorVencer = licenciasPorVencer; }

    public BigDecimal getRecaudadoAnio() { return recaudadoAnio; }
    public void setRecaudadoAnio(BigDecimal recaudadoAnio) { this.recaudadoAnio = recaudadoAnio; }
}
