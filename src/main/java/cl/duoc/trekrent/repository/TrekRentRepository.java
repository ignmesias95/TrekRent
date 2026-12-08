package cl.duoc.trekrent.repository;

import cl.duoc.trekrent.dao.ArriendoDAO;
import cl.duoc.trekrent.dao.ArriendoDAOImpl;
import cl.duoc.trekrent.dao.ClienteDAO;
import cl.duoc.trekrent.dao.ClienteDAOImpl;
import cl.duoc.trekrent.excepcion.ReglaNegocioException;
import cl.duoc.trekrent.modelo.Arriendo;
import cl.duoc.trekrent.modelo.Cliente;
import cl.duoc.trekrent.modelo.EstadoArriendo;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class TrekRentRepository {

    private final ClienteDAO clienteDAO;
    private final ArriendoDAO arriendoDAO;

    public TrekRentRepository() {
        this.clienteDAO = new ClienteDAOImpl();
        this.arriendoDAO = new ArriendoDAOImpl();
    }

    // ==================== GESTIÓN DE CLIENTES ====================

    public void registrarCliente(Cliente cliente) throws SQLException, ReglaNegocioException {
        if (cliente == null) {
            throw new ReglaNegocioException("El cliente no puede ser nulo.");
        }
        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el código " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);
    }

    public List<Cliente> obtenerTodosClientes() throws SQLException, ReglaNegocioException {
        return clienteDAO.listarTodos();
    }

    public void actualizarCliente(Cliente cliente) throws SQLException, ReglaNegocioException {
        if (cliente == null) {
            throw new ReglaNegocioException("El cliente no puede ser nulo.");
        }
        if (clienteDAO.buscarPorCodigo(cliente.getCodigo()).isEmpty()) {
            throw new ReglaNegocioException("No se encontró el cliente con código " + cliente.getCodigo() + " para actualizar.");
        }
        clienteDAO.actualizar(cliente);
    }

    public void eliminarCliente(String codigo) throws SQLException, ReglaNegocioException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ReglaNegocioException("Debe indicar el código del cliente a eliminar.");
        }
        String codigoNormalizado = codigo.trim().toUpperCase();

        if (clienteDAO.buscarPorCodigo(codigoNormalizado).isEmpty()) {
            throw new ReglaNegocioException("No existe un cliente con el código " + codigoNormalizado + ".");
        }

        boolean tieneArriendos = arriendoDAO.listarTodos().stream()
                .anyMatch(a -> a.getCliente().getCodigo().equalsIgnoreCase(codigoNormalizado));

        if (tieneArriendos) {
            throw new ReglaNegocioException("No se puede eliminar el cliente " + codigoNormalizado + " porque tiene arriendos asociados.");
        }

        clienteDAO.eliminar(codigoNormalizado);
    }

    // ==================== GESTIÓN DE ARRIENDOS ====================

    public void registrarArriendo(Arriendo arriendo) throws SQLException, ReglaNegocioException {
        if (arriendo == null) {
            throw new ReglaNegocioException("El arriendo no puede ser nulo.");
        }
        if (arriendoDAO.buscarPorCodigo(arriendo.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un arriendo registrado con el código " + arriendo.getCodigo() + ".");
        }
        if (clienteDAO.buscarPorCodigo(arriendo.getCliente().getCodigo()).isEmpty()) {
            throw new ReglaNegocioException("El cliente asociado (" + arriendo.getCliente().getCodigo() + ") no existe en la base de datos.");
        }
        arriendoDAO.insertar(arriendo);
    }

    public List<Arriendo> obtenerTodosArriendos() throws SQLException, ReglaNegocioException {
        return arriendoDAO.listarTodos();
    }

    public List<Arriendo> filtrarArriendosPorEstado(EstadoArriendo estado) throws SQLException, ReglaNegocioException {
        List<Arriendo> todos = arriendoDAO.listarTodos();
        if (estado == null) {
            return todos;
        }
        return todos.stream()
                .filter(a -> a.getEstado() == estado)
                .collect(Collectors.toList());
    }

    public void marcarArriendoComoEntregado(String codigoArriendo) throws SQLException, ReglaNegocioException {
        Arriendo arriendo = buscarArriendoObligatorio(codigoArriendo);
        arriendo.marcarEntregado(); // Valida regla de dominio: solo desde SOLICITADO
        arriendoDAO.actualizarEstado(arriendo.getCodigo(), arriendo.getEstado());
    }

    public void marcarArriendoComoDevuelto(String codigoArriendo) throws SQLException, ReglaNegocioException {
        Arriendo arriendo = buscarArriendoObligatorio(codigoArriendo);
        arriendo.marcarDevuelto(); // Valida regla de dominio: solo desde ENTREGADO
        arriendoDAO.actualizarEstado(arriendo.getCodigo(), arriendo.getEstado());
    }

    public void eliminarArriendo(String codigoArriendo) throws SQLException, ReglaNegocioException {
        Arriendo arriendo = buscarArriendoObligatorio(codigoArriendo);
        if (arriendo.getEstado() == EstadoArriendo.ENTREGADO) {
            throw new ReglaNegocioException("No se puede eliminar un arriendo en estado ENTREGADO. Debe marcarse como DEVUELTO primero.");
        }
        arriendoDAO.eliminar(arriendo.getCodigo());
    }

    public int calcularIngresosTotales() throws SQLException, ReglaNegocioException {
        return arriendoDAO.listarTodos().stream()
                .mapToInt(Arriendo::calcularTotal)
                .sum();
    }

    private Arriendo buscarArriendoObligatorio(String codigoArriendo) throws SQLException, ReglaNegocioException {
        if (codigoArriendo == null || codigoArriendo.trim().isEmpty()) {
            throw new ReglaNegocioException("Debe seleccionar o ingresar un código de arriendo válido.");
        }
        return arriendoDAO.buscarPorCodigo(codigoArriendo)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró el arriendo con código " + codigoArriendo.trim().toUpperCase() + "."));
    }
}