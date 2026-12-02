package pe.utp.autodev.dto;

import java.io.Serializable;
import java.time.LocalDate;
import pe.utp.autodev.entidad.Cliente;
import pe.utp.autodev.entidad.EstadoRegistro;

/**
 * Datos de un cliente que viajan entre las capas (patron DTO).
 * Evita exponer la entidad JPA en las vistas y en la API REST.
 */
public class ClienteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String ruc;
    private String razonSocial;
    private String contacto;
    private String correo;
    private String telefono;
    private LocalDate fechaRegistro;
    private EstadoRegistro estado;

    /** Constructor vacio requerido por JSF y JSON-B. */
    public ClienteDTO() {
    }

    /**
     * Copia los datos de la entidad.
     *
     * @param c entidad cliente
     * @return DTO con los mismos datos
     */
    public static ClienteDTO desde(Cliente c) {
        ClienteDTO d = new ClienteDTO();
        d.id = c.getId();
        d.ruc = c.getRuc();
        d.razonSocial = c.getRazonSocial();
        d.contacto = c.getContacto();
        d.correo = c.getCorreo();
        d.telefono = c.getTelefono();
        d.fechaRegistro = c.getFechaRegistro();
        d.estado = c.getEstado();
        return d;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }

    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }

    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public EstadoRegistro getEstado() { return estado; }
    public void setEstado(EstadoRegistro estado) { this.estado = estado; }
}
