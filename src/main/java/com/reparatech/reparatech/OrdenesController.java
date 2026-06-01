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

public class OrdenesController {

    @FXML private TableView<OrdenServicio> tablaOrdenes;
    @FXML private TableColumn<OrdenServicio, String> colFolio, colCliente, colEquipo, colEstado, colTotal, colFecha;
    @FXML private TableColumn<OrdenServicio, Void> colAcciones;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotalOrdenes;
    @FXML private ComboBox<String> cmbFiltroEstado;

    private final ObservableList<OrdenServicio> listaOrdenes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarColumnas();
        cargarDatosDeBD();
        configurarFiltro();

        // Inicializar el ComboBox de filtro con las 6 opciones
        if (cmbFiltroEstado != null) {
            cmbFiltroEstado.getItems().addAll("Todos", "Recibido", "Diagnóstico", "En Reparación", "Esperando Repuesto", "Listo", "Entregado");
            cmbFiltroEstado.setValue("Todos");
        }
    }

    private void configurarColumnas() {
        colFolio.setCellValueFactory(new PropertyValueFactory<>("folio"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colEquipo.setCellValueFactory(new PropertyValueFactory<>("equipo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado")); // Vinculación corregida
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalFormateado"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaIngreso"));

        // Renderizado de celdas para estados con colores
        colEstado.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    badge.setStyle("-fx-padding: 2 10; -fx-background-radius: 12; -fx-font-weight: bold; -fx-font-size: 10px;");

                    // Lógica de colores según el estado seleccionado
                    switch (item.toLowerCase()) {
                        case "listo":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #dcfce7; -fx-text-fill: #166534;");
                            break;
                        case "en reparación":
                        case "diagnóstico":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #fef3c7; -fx-text-fill: #92400e;");
                            break;
                        case "recibido":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #dbeafe; -fx-text-fill: #1e40af;");
                            break;
                        case "esperando repuesto":
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #ffedd5; -fx-text-fill: #9a3412;");
                            break;
                        default:
                            badge.setStyle(badge.getStyle() + "-fx-background-color: #e2e8f0; -fx-text-fill: #475569;");
                            break;
                    }
                    setGraphic(badge);
                    setStyle("-fx-alignment: CENTER;");
                }
            }
        });

        // Botón Ver 👁
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button btnVer = new Button("👁");
            {
                btnVer.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-font-size: 16px;");
                btnVer.setOnAction(e -> abrirDetalleOrden(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnVer);
                setStyle("-fx-alignment: CENTER;");
            }
        });
    }

    private void cargarDatosDeBD() {
        listaOrdenes.clear();
        String query = "SELECT o.ID_Orden, o.Folio, c.Nombre as Cliente, " +
                "(e.Marca + ' ' + e.Modelo) as Equipo, o.Estado, o.Total, o.Fecha_Ingreso " +
                "FROM Ordenes_Servicio o " +
                "JOIN Equipos e ON o.ID_Equipo = e.ID_Equipo " +
                "JOIN Clientes c ON e.ID_Cliente = c.ID_Cliente";

        try (Connection con = ConexionDB.obtenerConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            while (rs.next()) {
                listaOrdenes.add(new OrdenServicio(
                        rs.getInt("ID_Orden"), rs.getString("Folio"), rs.getString("Cliente"),
                        rs.getString("Equipo"), rs.getString("Estado"), rs.getDouble("Total"),
                        rs.getTimestamp("Fecha_Ingreso")));
            }
            if (lblTotalOrdenes != null) lblTotalOrdenes.setText(listaOrdenes.size() + " órdenes registradas");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // MÉTODO RECUPERADO: Abre la ventana para crear una nueva orden
    @FXML
    private void nuevaOrden() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/reparatech/reparatech/nueva-orden-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nueva Orden de Servicio");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarDatosDeBD(); // Refrescar tras crear
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void abrirDetalleOrden(OrdenServicio orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/reparatech/reparatech/detalle-orden-view.fxml"));
            Parent root = loader.load();
            DetalleOrdenController controller = loader.getController();
            controller.cargarDatos(orden);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            cargarDatosDeBD(); // Refrescar tras cerrar el detalle por si hubo cambios de estado
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void configurarFiltro() {
        FilteredList<OrdenServicio> filteredData = new FilteredList<>(listaOrdenes, p -> true);

        // Listener para el campo de texto y el ComboBox de estado
        txtBuscar.textProperty().addListener((obs, old, newValue) -> aplicarFiltros(filteredData));
        cmbFiltroEstado.valueProperty().addListener((obs, old, newValue) -> aplicarFiltros(filteredData));

        tablaOrdenes.setItems(filteredData);
    }

    private void aplicarFiltros(FilteredList<OrdenServicio> filteredData) {
        filteredData.setPredicate(orden -> {
            String textoBusqueda = txtBuscar.getText() == null ? "" : txtBuscar.getText().toLowerCase();
            String estadoFiltro = cmbFiltroEstado.getValue();

            // Filtro por texto
            boolean coincideTexto = orden.getFolio().toLowerCase().contains(textoBusqueda) ||
                    orden.getCliente().toLowerCase().contains(textoBusqueda) ||
                    orden.getEquipo().toLowerCase().contains(textoBusqueda);

            // Filtro por ComboBox de estado
            boolean coincideEstado = (estadoFiltro == null || estadoFiltro.equals("Todos") ||
                    (orden.getEstado() != null && orden.getEstado().equals(estadoFiltro)));

            return coincideTexto && coincideEstado;
        });
    }
}