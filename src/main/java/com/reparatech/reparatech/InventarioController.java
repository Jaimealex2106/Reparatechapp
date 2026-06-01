package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;

public class InventarioController {

    // Variables de la interfaz (Deben coincidir con el fx:id del FXML)
    @FXML private Label lblTotalRepuestos, lblStockBajo, lblValorInventario, lblConteoRepuestos;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Repuesto> tablaInventario;
    @FXML private TableColumn<Repuesto, String> colNombre, colSKU, colCategoria, colUbicacion;
    @FXML private TableColumn<Repuesto, Integer> colStock;
    @FXML private TableColumn<Repuesto, Double> colCosto, colPrecio;
    @FXML private TableColumn<Repuesto, Void> colAcciones;

    private ObservableList<Repuesto> listaRepuestos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        cargarDatos();
        configurarBusqueda();
    }

    private void configurarColumnas() {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colSKU.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colCosto.setCellValueFactory(new PropertyValueFactory<>("costoUnitario"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));
        colUbicacion.setCellValueFactory(new PropertyValueFactory<>("ubicacion"));

        // Lógica visual para la columna de Stock
        colStock.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Repuesto r = getTableRow().getItem();
                    setText(r.getStockActual() + " / mín " + r.getStockMinimo());

                    // Si el stock es menor al mínimo, pintar de rojo
                    if (r.getStockActual() < r.getStockMinimo()) {
                        setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #22c55e;"); // Verde si es suficiente
                    }
                }
            }
        });

        // Columna de Acciones con el botón de edición (Lápiz)
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button btnEdit = new Button("✎");
            {
                btnEdit.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 16px;");
                btnEdit.setOnAction(e -> abrirEdicion(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnEdit);
            }
        });
    }

    private void configurarBusqueda() {
        FilteredList<Repuesto> filteredData = new FilteredList<>(listaRepuestos, p -> true);
        txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(repuesto -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();
                return repuesto.getNombre().toLowerCase().contains(lowerCaseFilter) ||
                        repuesto.getSku().toLowerCase().contains(lowerCaseFilter);
            });
        });
        tablaInventario.setItems(filteredData);
    }

    public void cargarDatos() {
        listaRepuestos.clear();
        int bajoStock = 0;
        double valorTotal = 0;

        String query = "SELECT * FROM Inventario";
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Repuesto r = new Repuesto(
                        rs.getInt("ID_Repuesto"),
                        rs.getString("Nombre_Pieza"),
                        rs.getString("SKU"),
                        rs.getString("Categoria"),
                        rs.getInt("Stock_Actual"),
                        rs.getInt("Stock_Minimo"),
                        rs.getDouble("Costo_Unitario"),
                        rs.getDouble("Precio_Venta"),
                        rs.getString("Ubicacion")
                );
                listaRepuestos.add(r);

                // Cálculos para las tarjetas de resumen
                if (r.getStockActual() < r.getStockMinimo()) bajoStock++;
                valorTotal += (r.getStockActual() * r.getCostoUnitario());
            }

            // Actualizar etiquetas superiores
            lblTotalRepuestos.setText(String.valueOf(listaRepuestos.size()));
            lblStockBajo.setText(String.valueOf(bajoStock));
            lblValorInventario.setText("$" + String.format("%.2f", valorTotal));
            lblConteoRepuestos.setText(listaRepuestos.size() + " repuestos registrados");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Este método resuelve el error "Cannot resolve symbol 'nuevoRepuesto'"
    @FXML
    private void nuevoRepuesto() {
        abrirEdicion(null); // Pasar null indica que es un registro nuevo
    }

    private void abrirEdicion(Repuesto r) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("editar-repuesto-view.fxml"));
            Parent root = loader.load();

            EditarRepuestoController controller = loader.getController();
            controller.initData(r); // Pasa los datos (o null) al modal

            Stage stage = new Stage();
            stage.setTitle(r == null ? "Nuevo Repuesto" : "Editar Repuesto");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarDatos(); // Refrescar la tabla al volver
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}