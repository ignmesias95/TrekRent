package cl.duoc.trekrent.dao;

import cl.duoc.trekrent.conexion.ConexionBD;
import cl.duoc.trekrent.excepcion.ReglaNegocioException;
import cl.duoc.trekrent.modelo.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArriendoDAOImpl implements ArriendoDAO {

    @Override
    public void insertar(Arriendo arriendo) throws SQLException {
        String sql = "INSERT INTO arriendo (codigo, cliente_codigo, tipo_equipo, dias, tarifa_diaria, capacidad_personas, aro, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, arriendo.getCodigo());
            ps.setString(2, arriendo.getCliente().getCodigo());
            ps.setString(3, arriendo.getTipoEquipo());
            ps.setInt(4, arriendo.getDias());
            ps.setInt(5, arriendo.getTarifaDiaria());

            if (arriendo instanceof ArriendoCarpa carpa) {
                ps.setInt(6, carpa.getCapacidadPersonas());
                ps.setNull(7, Types.INTEGER);
            } else if (arriendo instanceof ArriendoBicicleta bici) {
                ps.setNull(6, Types.INTEGER);
                ps.setInt(7, bici.getAro());
            } else {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.INTEGER);
            }

            ps.setString(8, arriendo.getEstado().name());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Arriendo> listarTodos() throws SQLException, ReglaNegocioException {
        List<Arriendo> arriendos = new ArrayList<>();
        String sql = "SELECT a.codigo, a.tipo_equipo, a.dias, a.tarifa_diaria, a.capacidad_personas, a.aro, a.estado, " +
                "c.codigo AS cliente_codigo, c.nombre AS cliente_nombre, c.telefono AS cliente_telefono " +
                "FROM arriendo a " +
                "INNER JOIN cliente c ON a.cliente_codigo = c.codigo " +
                "ORDER BY a.codigo ASC";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                arriendos.add(mapearArriendo(rs));
            }
        }
        return arriendos;
    }

    @Override
    public Optional<Arriendo> buscarPorCodigo(String codigo) throws SQLException, ReglaNegocioException {
        String sql = "SELECT a.codigo, a.tipo_equipo, a.dias, a.tarifa_diaria, a.capacidad_personas, a.aro, a.estado, " +
                "c.codigo AS cliente_codigo, c.nombre AS cliente_nombre, c.telefono AS cliente_telefono " +
                "FROM arriendo a " +
                "INNER JOIN cliente c ON a.cliente_codigo = c.codigo " +
                "WHERE a.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearArriendo(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public void actualizarEstado(String codigo, EstadoArriendo nuevoEstado) throws SQLException {
        String sql = "UPDATE arriendo SET estado = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigo.trim().toUpperCase());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM arriendo WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            ps.executeUpdate();
        }
    }

    private Arriendo mapearArriendo(ResultSet rs) throws SQLException, ReglaNegocioException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_codigo"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_telefono")
        );

        String codigo = rs.getString("codigo");
        String tipoEquipo = rs.getString("tipo_equipo");
        int dias = rs.getInt("dias");
        int tarifaDiaria = rs.getInt("tarifa_diaria");
        EstadoArriendo estado = EstadoArriendo.valueOf(rs.getString("estado"));

        Arriendo arriendo;
        if ("CARPA".equalsIgnoreCase(tipoEquipo)) {
            int capacidad = rs.getInt("capacidad_personas");
            arriendo = new ArriendoCarpa(codigo, cliente, dias, tarifaDiaria, capacidad);
        } else if ("BICICLETA".equalsIgnoreCase(tipoEquipo)) {
            int aro = rs.getInt("aro");
            arriendo = new ArriendoBicicleta(codigo, cliente, dias, tarifaDiaria, aro);
        } else {
            throw new ReglaNegocioException("Tipo de equipo desconocido en base de datos: " + tipoEquipo);
        }

        arriendo.setEstado(estado);
        return arriendo;
    }
}