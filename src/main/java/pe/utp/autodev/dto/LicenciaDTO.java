package pe.utp.autodev.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import pe.utp.autodev.entidad.EstadoLicencia;

/**
 * Vista plana de una licencia con los datos de su cliente y producto (patron DTO).
 * La consulta JPQL la llena directamente con una expresion {@code SELECT new}.
 */
public class LicenciaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String ruc;
    private String razonSocial;
    private String contacto;
    private String producto;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private BigDecimal montoContrato;
    private EstadoLicencia estado;
    private Long diasRestantes;
    private NivelAlerta nivelAlerta;

    /** Constructor vacio requerido por JSF y JSON-B. */
    public LicenciaDTO() {
    }

    /**
     * Constructor usado por la proyeccion JPQL.
     *
     * @param id identificador de la licencia
     * @param ruc RUC del cliente
     * @param razonSocial razon social del cliente
     * @param contacto persona de contacto del cliente
     * @param producto nombre del producto
     * @param fechaInicio inicio de la vigencia
     * @param fechaFin fin de la vigencia
     * @param montoContrato monto pactado
     * @param estado estado de la licencia
     */
    public LicenciaDTO(Integer id, String ruc, String razonSocial, String contacto, String producto,
                       LocalDate fechaInicio, LocalDate fechaFin, BigDecimal montoContrato,
                       EstadoLicencia estado) {
        this.id = id;
        this.ruc = ruc;
        this.razonSocial = razonSocial;
        this.contacto = contacto;
        this.producto = producto;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.montoContrato = montoContrato;
        this.estado = estado;
    }

    /**
     * Calcula los dias que faltan para el fin de la vigencia (negativo si ya vencio).
     *
     * @param hoy fecha de referencia
     * @return este mismo objeto, para encadenar
     */
    public LicenciaDTO calcularDiasRestantes(LocalDate hoy) {
        this.diasRestantes = fechaFin == null ? null : ChronoUnit.DAYS.between(hoy, fechaFin);
        return this;
    }

    /**
     * Calcula los dias restantes y el nivel de alerta (RF12 y RF13).
     *
     * @param hoy fecha de referencia
     * @param diasCriticos plazo en dias para considerar la licencia critica
     * @return este mismo objeto, para encadenar
     */
    public LicenciaDTO evaluar(LocalDate hoy, int diasCriticos) {
        calcularDiasRestantes(hoy);
        if (estado == EstadoLicencia.ANULADA) {
            nivelAlerta = NivelAlerta.ANULADA;
        } else if (estado == EstadoLicencia.VENCIDA || diasRestantes < 0) {
            nivelAlerta = NivelAlerta.VENCIDA;
        } else if (diasRestantes <= diasCriticos) {
            nivelAlerta = NivelAlerta.CRITICA;
        } else {
            nivelAlerta = NivelAlerta.NORMAL;
        }
        return this;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getMontoContrato() { return montoContrato; }
    public void setMontoContrato(BigDecimal montoContrato) { this.montoContrato = montoContrato; }

    public EstadoLicencia getEstado() { return estado; }
    public void setEstado(EstadoLicencia estado) { this.estado = estado; }

    public Long getDiasRestantes() { return diasRestantes; }
    public void setDiasRestantes(Long diasRestantes) { this.diasRestantes = diasRestantes; }

    public NivelAlerta getNivelAlerta() { return nivelAlerta; }
    public void setNivelAlerta(NivelAlerta nivelAlerta) { this.nivelAlerta = nivelAlerta; }
}
