package pe.utp.autodev.entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Licencia anual de un producto contratada por un cliente.
 * Resuelve la relacion muchos a muchos entre {@link Cliente} y {@link Producto}.
 * Tabla {@code licencia}.
 */
@Entity
@Table(name = "licencia")
public class Licencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_licencia")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(name = "monto_contrato", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoContrato;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "estado", nullable = false, length = 12)
    private EstadoLicencia estado = EstadoLicencia.VIGENTE;

    /**
     * Crea una licencia anual (RF08, RF09 y RF10): termina un anio despues del inicio
     * y su monto es el precio anual del producto.
     *
     * @param cliente cliente que contrata
     * @param producto producto contratado
     * @param inicio fecha de inicio de la vigencia
     * @return licencia nueva en estado VIGENTE
     */
    public static Licencia anual(Cliente cliente, Producto producto, LocalDate inicio) {
        Licencia l = new Licencia();
        l.cliente = cliente;
        l.producto = producto;
        l.fechaInicio = inicio;
        l.fechaFin = inicio.plusYears(1);
        l.montoContrato = producto.getPrecioAnual();
        l.estado = EstadoLicencia.VIGENTE;
        return l;
    }

    /**
     * Anula la licencia (RF16).
     *
     * @throws IllegalStateException si la licencia no esta vigente
     */
    public void anular() {
        if (estado != EstadoLicencia.VIGENTE) {
            throw new IllegalStateException("Solo se puede anular una licencia vigente");
        }
        estado = EstadoLicencia.ANULADA;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public BigDecimal getMontoContrato() { return montoContrato; }
    public void setMontoContrato(BigDecimal montoContrato) { this.montoContrato = montoContrato; }

    public EstadoLicencia getEstado() { return estado; }
    public void setEstado(EstadoLicencia estado) { this.estado = estado; }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Licencia l && id != null && id.equals(l.id));
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
