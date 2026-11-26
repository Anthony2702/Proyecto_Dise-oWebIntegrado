package pe.utp.autodev.dto;

import java.io.Serializable;
import pe.utp.autodev.entidad.Rol;
import pe.utp.autodev.entidad.Usuario;

/** Datos del usuario autenticado que se guardan en la sesion. No incluye la clave. */
public class UsuarioSesionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Integer id;
    private final String nombres;
    private final String correo;
    private final Rol rol;

    /**
     * @param id identificador del usuario
     * @param nombres nombre para mostrar
     * @param correo correo de acceso
     * @param rol perfil del usuario
     */
    public UsuarioSesionDTO(Integer id, String nombres, String correo, Rol rol) {
        this.id = id;
        this.nombres = nombres;
        this.correo = correo;
        this.rol = rol;
    }

    /**
     * @param u entidad usuario
     * @return datos de sesion sin la clave
     */
    public static UsuarioSesionDTO desde(Usuario u) {
        return new UsuarioSesionDTO(u.getId(), u.getNombres(), u.getCorreo(), u.getRol());
    }

    public Integer getId() { return id; }
    public String getNombres() { return nombres; }
    public String getCorreo() { return correo; }
    public Rol getRol() { return rol; }

    /** @return {@code true} si el usuario es administrador */
    public boolean isAdministrador() {
        return rol == Rol.ADMINISTRADOR;
    }
}
