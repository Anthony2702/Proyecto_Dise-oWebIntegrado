package pe.utp.autodev.dao;

import java.util.List;
import pe.utp.autodev.entidad.Producto;

/** Acceso a datos del catalogo de productos. */
public interface ProductoDAO extends GenericDAO<Producto, Integer> {

    /** @return productos activos ordenados por nombre */
    List<Producto> listarActivos();
}
