package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import java.io.IOException;
import java.sql.*;

/**
 * Controlador de la vista de Clientes.
 *
 * CORRECCIONES:
 * - ResultSet ahora dentro de try-with-resources (evita fuga de cursores)
 * - Errores SQL muestran alerta al usuario en lugar de solo imprimir en consola
 */
public class ClientesController {

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colNombre, colTelefono, colCorreo, colDireccion;
    @FXML private TableColumn<Cliente, Void> colAcciones;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotalClientes;

    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        configurarAcciones();
        cargarClientes();
    }

    private void configurarAcciones() {
        Callback<TableColumn<Cliente, Void>, TableCell<Cliente, Void>> cellFactory = param -> new TableCell<>() {
            private final Button btnEdit   = new Button("✎");
            private final Button btnDelete = new Button("🗑");
            private final HBox pane = new HBox(10, btnEdit, btnDelete);
            {
                btnEdit.setStyle("-fx-background-color: transparent; -fx-text-fill: #2563eb; -fx-cursor: hand; -fx-font-size: 16px;");
                btnDelete.setStyle("-fx-background-color: transparent; -fx-text-fill: #ef4444; -fx-cursor: hand; -fx-font-size: 16px;");

                btnEdit.setOnAction(e -> abrirFormularioCliente(getTableView().getItems().get(getIndex())));
                btnDelete.setOnAction(e -> eliminarCliente(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        };
        colAcciones.setCellFactory(cellFactory);
    }

    @FXML
    private void buscarCliente() {
        String filtro = txtBuscar.getText().trim();
        String sql = "SELECT * FROM Clientes WHERE nombre LIKE ? OR correo LIKE ? OR direccion LIKE ? OR telefono LIKE ?";

        listaClientes.clear();
        // CORRECCION: ResultSet dentro de try-with-resources para garantizar cierre
        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String pattern = "%" + filtro + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);

            try (ResultSet rs = ps.executeQuery()) {  // <-- CORRECCION CLAVE
                while (rs.next()) {
                    listaClientes.add(new Cliente(
                            rs.getInt("ID_Cliente"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo"),
                            rs.getString("direccion")
                    ));
                }
            }
            tablaClientes.setItems(listaClientes);
            lblTotalClientes.setText(listaClientes.size() + " clientes encontrados");

        } catch (SQLException e) {
            mostrarErrorBD("cargar clientes", e);
        }
    }

    private void cargarClientes() {
        buscarCliente();
    }

    @FXML
    private void nuevoCliente() {
        abrirFormularioCliente(null);
    }

    private void abrirFormularioCliente(Cliente cliente) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("nuevo-cliente-view.fxml"));
            Parent root = loader.load();

            NuevoClienteController controller = loader.getController();
            if (cliente != null) {
                controller.setClienteEdicion(cliente);
            }

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(cliente == null ? "Nuevo Cliente" : "Editar Cliente");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarClientes();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void eliminarCliente(Cliente cliente) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar a " + cliente.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                try (Connection conn = ConexionDB.obtenerConexion();
                     PreparedStatement ps = conn.prepareStatement(
                             "DELETE FROM Clientes WHERE ID_Cliente = ?")) {
                    ps.setInt(1, cliente.getId());
                    ps.executeUpdate();
                    cargarClientes();
                } catch (SQLException e) {
                    // El cliente puede tener equipos u ordenes asociadas
                    mostrarError("No se puede eliminar",
                            "Este cliente tiene equipos u órdenes asociadas. Elimínalos primero.");
                }
            }
        });
    }

    // --- Utilitarios de UI ---

    private void mostrarErrorBD(String contexto, SQLException e) {
        e.printStackTrace();
        mostrarError("Error de base de datos",
                "Ocurrió un error al " + contexto + ".\nVerifica la conexión a la base de datos.");
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

