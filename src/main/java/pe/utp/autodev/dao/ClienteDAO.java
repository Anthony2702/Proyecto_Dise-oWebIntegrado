package pe.utp.autodev.dao;

import java.util.List;
import java.util.Optional;
import pe.utp.autodev.entidad.Cliente;

/** Acceso a datos de clientes. */
public interface ClienteDAO extends GenericDAO<Cliente, Integer> {

    /**
     * @param ruc RUC de 11 digitos
     * @return el cliente si existe
     */
    Optional<Cliente> buscarPorRuc(String ruc);

    /**
     * @param ruc RUC de 11 digitos
     * @return {@code true} si ya hay un cliente con ese RUC
     */
    boolean existeRuc(String ruc);

    /** @return clientes activos ordenados por razon social */
    List<Cliente> listarActivos();

    /** @return cantidad de clientes activos */
    long contarActivos();
}
