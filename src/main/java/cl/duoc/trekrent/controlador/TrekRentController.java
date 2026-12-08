package cl.duoc.trekrent.controlador;

import cl.duoc.trekrent.excepcion.ReglaNegocioException;
import cl.duoc.trekrent.modelo.*;
import cl.duoc.trekrent.repository.TrekRentRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TrekRentController {

    private final TrekRentRepository repository = new TrekRentRepository();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    // ==================== CONTROLES PESTAÑA CLIENTES ====================
    @FXML private TextField txtClienteCodigo;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteTelefono;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colClienteCodigo;
    @FXML private TableColumn<Cliente, String> colClienteNombre;
    @FXML private TableColumn<Cliente, String> colClienteTelefono;

    // ==================== CONTROLES PESTAÑA ARRIENDOS ====================
    @FXML private TextField txtArriendoCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipoEquipo;
    @FXML private TextField txtDias;
    @FXML private TextField txtTarifaDiaria;
    @FXML private Label lblAtributoEspecifico;
    @FXML private TextField txtAtributoEspecifico;
    @FXML private TextField txtDescuento;
    @FXML private Label lblTotalCalculado;

    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Label lblIngresosTotales;

    @FXML private TableView<Arriendo> tblArriendos;
    @FXML private TableColumn<Arriendo, String> colArrCodigo;
    @FXML private TableColumn<Arriendo, String> colArrCliente;
    @FXML private TableColumn<Arriendo, String> colArrTipo;
    @FXML private TableColumn<Arriendo, String> colArrDetalle;
    @FXML private TableColumn<Arriendo, Number> colArrDias;
    @FXML private TableColumn<Arriendo, String> colArrTarifa;
    @FXML private TableColumn<Arriendo, String> colArrTotal;
    @FXML private TableColumn<Arriendo, String> colArrEstado;

    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private final ObservableList<Arriendo> listaArriendos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarTablaClientes();
        configurarTablaArriendos();
        configurarCombos();
        cargarDatosIniciales();
    }

    private void configurarTablaClientes() {
        colClienteCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colClienteNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombre()));
        colClienteTelefono.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelefono()));
        tblClientes.setItems(listaClientes);

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                txtClienteCodigo.setText(seleccionado.getCodigo());
                txtClienteNombre.setText(seleccionado.getNombre());
                txtClienteTelefono.setText(seleccionado.getTelefono());
            }
        });
    }

    private void configurarTablaArriendos() {
        colArrCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colArrCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombreCliente()));
        colArrTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoEquipo()));
        colArrDetalle.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().describirEquipo()));
        colArrDias.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getDias()));
        colArrTarifa.setCellValueFactory(data -> new SimpleStringProperty(formatoMoneda.format(data.getValue().getTarifaDiaria())));
        colArrTotal.setCellValueFactory(data -> new SimpleStringProperty(formatoMoneda.format(data.getValue().calcularTotal())));
        colArrEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().name()));
        tblArriendos.setItems(listaArriendos);
    }

    private void configurarCombos() {
        cmbCliente.setItems(listaClientes);

        cmbTipoEquipo.setItems(FXCollections.observableArrayList("CARPA", "BICICLETA"));
        cmbTipoEquipo.getSelectionModel().selectFirst();
        cmbTipoEquipo.valueProperty().addListener((obs, viejo, nuevo) -> actualizarEtiquetaEquipo(nuevo));
        actualizarEtiquetaEquipo("CARPA");

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("TODOS", "SOLICITADO", "ENTREGADO", "DEVUELTO"));
        cmbFiltroEstado.getSelectionModel().selectFirst();
        cmbFiltroEstado.valueProperty().addListener((obs, viejo, nuevo) -> filtrarArriendos());
    }

    private void actualizarEtiquetaEquipo(String tipo) {
        if ("BICICLETA".equalsIgnoreCase(tipo)) {
            lblAtributoEspecifico.setText("Aro Bicicleta:");
            txtAtributoEspecifico.setPromptText("Ej: 29");
        } else {
            lblAtributoEspecifico.setText("Capacidad (personas):");
            txtAtributoEspecifico.setPromptText("Ej: 4");
        }
    }

    private void cargarDatosIniciales() {
        refrescarClientes();
        refrescarArriendos();
    }

    // ==================== ACCIONES CLIENTES ====================

    @FXML
    private void onRegistrarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    txtClienteCodigo.getText(),
                    txtClienteNombre.getText(),
                    txtClienteTelefono.getText()
            );
            repository.registrarCliente(nuevo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Registrado",
                    "El cliente " + nuevo.getCodigo() + " fue registrado correctamente.");
            limpiarFormularioCliente();
            refrescarClientes();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo guardar el cliente: " + e.getMessage());
        }
    }

    @FXML
    private void onActualizarCliente() {
        try {
            Cliente actualizado = new Cliente(
                    txtClienteCodigo.getText(),
                    txtClienteNombre.getText(),
                    txtClienteTelefono.getText()
            );
            repository.actualizarCliente(actualizado);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Actualizado",
                    "Los datos del cliente " + actualizado.getCodigo() + " fueron actualizados.");
            limpiarFormularioCliente();
            refrescarClientes();
            refrescarArriendos();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo actualizar el cliente: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminarCliente() {
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        String codigo = seleccionado != null ? seleccionado.getCodigo() : txtClienteCodigo.getText();
        try {
            repository.eliminarCliente(codigo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente Eliminado", "El cliente fue eliminado correctamente.");
            limpiarFormularioCliente();
            refrescarClientes();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo eliminar el cliente: " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarCliente() {
        limpiarFormularioCliente();
    }

    private void limpiarFormularioCliente() {
        txtClienteCodigo.clear();
        txtClienteNombre.clear();
        txtClienteTelefono.clear();
        tblClientes.getSelectionModel().clearSelection();
    }

    private void refrescarClientes() {
        try {
            listaClientes.setAll(repository.obtenerTodosClientes());
        } catch (SQLException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar clientes", e.getMessage());
        }
    }

    // ==================== ACCIONES ARRIENDOS ====================

    @FXML
    private void onCalcularVistaPrevia() {
        try {
            int dias = Integer.parseInt(txtDias.getText().trim());
            int tarifa = Integer.parseInt(txtTarifaDiaria.getText().trim());
            if (dias <= 0 || tarifa <= 0) {
                throw new ReglaNegocioException("Días y tarifa deben ser mayores a 0.");
            }
            int subtotal = dias * tarifa;

            String descTexto = txtDescuento.getText().trim();
            if (!descTexto.isEmpty()) {
                double desc = Double.parseDouble(descTexto);
                if (desc < 0 || desc > 100) {
                    throw new ReglaNegocioException("El descuento debe estar entre 0 y 100%.");
                }
                int totalConDesc = (int) Math.round(subtotal * (1.0 - desc / 100.0));
                lblTotalCalculado.setText(formatoMoneda.format(totalConDesc) + " (c/desc)");
            } else {
                lblTotalCalculado.setText(formatoMoneda.format(subtotal));
            }
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato Numérico", "Ingrese valores numéricos válidos en Días, Tarifa y Descuento.");
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        }
    }

    @FXML
    private void onRegistrarArriendo() {
        try {
            String codigo = txtArriendoCodigo.getText();
            Cliente cliente = cmbCliente.getValue();
            String tipo = cmbTipoEquipo.getValue();

            int dias = parsearEntero(txtDias.getText(), "Los días deben ser un número entero válido.");
            int tarifa = parsearEntero(txtTarifaDiaria.getText(), "La tarifa diaria debe ser un número entero válido.");
            int atributoEspecifico = parsearEntero(txtAtributoEspecifico.getText(),
                    "CARPA".equals(tipo) ? "La capacidad de personas debe ser un número entero." : "El aro debe ser un número entero.");

            Arriendo nuevoArriendo;
            if ("BICICLETA".equalsIgnoreCase(tipo)) {
                nuevoArriendo = new ArriendoBicicleta(codigo, cliente, dias, tarifa, atributoEspecifico);
            } else {
                nuevoArriendo = new ArriendoCarpa(codigo, cliente, dias, tarifa, atributoEspecifico);
            }

            repository.registrarArriendo(nuevoArriendo);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Arriendo Registrado",
                    "Arriendo " + nuevoArriendo.getCodigo() + " creado en estado SOLICITADO.\nTotal: " +
                            formatoMoneda.format(nuevoArriendo.calcularTotal()));
            limpiarFormularioArriendo();
            refrescarArriendos();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", "No se pudo registrar el arriendo: " + e.getMessage());
        }
    }

    @FXML
    private void onMarcarEntregado() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione un arriendo de la tabla para marcarlo como ENTREGADO.");
            return;
        }
        try {
            repository.marcarArriendoComoEntregado(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "El arriendo " + seleccionado.getCodigo() + " ahora está ENTREGADO.");
            refrescarArriendos();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Transición Inválida", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onMarcarDevuelto() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione un arriendo de la tabla para marcarlo como DEVUELTO.");
            return;
        }
        try {
            repository.marcarArriendoComoDevuelto(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado Actualizado",
                    "El arriendo " + seleccionado.getCodigo() + " fue marcado como DEVUELTO.");
            refrescarArriendos();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Transición Inválida", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminarArriendo() {
        Arriendo seleccionado = tblArriendos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección Requerida", "Seleccione un arriendo de la tabla para eliminar.");
            return;
        }
        try {
            repository.eliminarArriendo(seleccionado.getCodigo());
            mostrarAlerta(Alert.AlertType.INFORMATION, "Arriendo Eliminado",
                    "El arriendo " + seleccionado.getCodigo() + " fue eliminado.");
            refrescarArriendos();
        } catch (ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onLimpiarArriendo() {
        limpiarFormularioArriendo();
    }

    private void limpiarFormularioArriendo() {
        txtArriendoCodigo.clear();
        cmbCliente.getSelectionModel().clearSelection();
        cmbTipoEquipo.getSelectionModel().selectFirst();
        txtDias.clear();
        txtTarifaDiaria.clear();
        txtAtributoEspecifico.clear();
        txtDescuento.clear();
        lblTotalCalculado.setText("$0");
    }

    private void filtrarArriendos() {
        try {
            String filtro = cmbFiltroEstado.getValue();
            List<Arriendo> resultado;
            if (filtro == null || "TODOS".equals(filtro)) {
                resultado = repository.obtenerTodosArriendos();
            } else {
                resultado = repository.filtrarArriendosPorEstado(EstadoArriendo.valueOf(filtro));
            }
            listaArriendos.setAll(resultado);
            lblIngresosTotales.setText(formatoMoneda.format(repository.calcularIngresosTotales()));
        } catch (SQLException | ReglaNegocioException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al filtrar arriendos", e.getMessage());
        }
    }

    private void refrescarArriendos() {
        filtrarArriendos();
    }

    private int parsearEntero(String texto, String mensajeError) throws ReglaNegocioException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ReglaNegocioException(mensajeError);
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException(mensajeError);
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}