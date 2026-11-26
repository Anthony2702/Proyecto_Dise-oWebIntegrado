package pe.utp.autodev.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import pe.utp.autodev.entidad.Producto;

/** Datos de un producto del catalogo (patron DTO). */
public class ProductoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private BigDecimal precioAnual;

    /** Constructor vacio requerido por JSF y JSON-B. */
    public ProductoDTO() {
    }

    /**
     * @param p entidad producto
     * @return DTO con los mismos datos
     */
    public static ProductoDTO desde(Producto p) {
        ProductoDTO d = new ProductoDTO();
        d.id = p.getId();
        d.codigo = p.getCodigo();
        d.nombre = p.getNombre();
        d.descripcion = p.getDescripcion();
        d.precioAnual = p.getPrecioAnual();
        return d;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public BigDecimal getPrecioAnual() { return precioAnual; }
    public void setPrecioAnual(BigDecimal precioAnual) { this.precioAnual = precioAnual; }
}
