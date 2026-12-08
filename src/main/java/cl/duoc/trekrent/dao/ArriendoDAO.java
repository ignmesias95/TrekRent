package cl.duoc.trekrent.dao;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;
import cl.duoc.trekrent.modelo.Arriendo;
import cl.duoc.trekrent.modelo.EstadoArriendo;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ArriendoDAO {
    void insertar(Arriendo arriendo) throws SQLException;
    List<Arriendo> listarTodos() throws SQLException, ReglaNegocioException;
    Optional<Arriendo> buscarPorCodigo(String codigo) throws SQLException, ReglaNegocioException;
    void actualizarEstado(String codigo, EstadoArriendo nuevoEstado) throws SQLException;
    void eliminar(String codigo) throws SQLException;
}