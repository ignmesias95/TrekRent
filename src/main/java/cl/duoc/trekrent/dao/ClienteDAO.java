package cl.duoc.trekrent.dao;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;
import cl.duoc.trekrent.modelo.Cliente;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDAO {
    void insertar(Cliente cliente) throws SQLException;
    List<Cliente> listarTodos() throws SQLException, ReglaNegocioException;
    Optional<Cliente> buscarPorCodigo(String codigo) throws SQLException, ReglaNegocioException;
    void actualizar(Cliente cliente) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}