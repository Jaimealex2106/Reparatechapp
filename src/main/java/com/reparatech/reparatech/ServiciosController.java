package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.util.Callback;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.sql.*;

public class ServiciosController {
    @FXML private TableView<Servicio> tablaServicios;
    @FXML private TableColumn<Servicio, Integer> colId;
    @FXML private TableColumn<Servicio, String> colNombre;
    @FXML private TableColumn<Servicio, Double> colPrecio;
    @FXML private TableColumn<Servicio, Void> colAcciones;

    private ObservableList<Servicio> listaServicios = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioBase"));

        configurarBotonEditar();
        cargarDatos();
    }

    private void cargarDatos() {
        listaServicios.clear();
        String sql = "SELECT ID_Servicio, Nombre, Precio_Base FROM Servicios";
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                listaServicios.add(new Servicio(
                        rs.getInt("ID_Servicio"),
                        rs.getString("Nombre"),
                        rs.getDouble("Precio_Base")
                ));
            }
            tablaServicios.setItems(listaServicios);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void configurarBotonEditar() {
        Callback<TableColumn<Servicio, Void>, TableCell<Servicio, Void>> cellFactory = param -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            {
                btnEditar.setStyle("-fx-background-color: #1e293b; -fx-text-fill: white; -fx-background-radius: 5; -fx-cursor: hand;");
                btnEditar.setOnAction(event -> {
                    Servicio servicio = getTableView().getItems().get(getIndex());
                    abrirModalEdicion(servicio);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else {
                    HBox pane = new HBox(btnEditar);
                    pane.setStyle("-fx-alignment: CENTER;");
                    setGraphic(pane);
                }
            }
        };
        colAcciones.setCellFactory(cellFactory);
    }

    @FXML
    private void nuevoServicio() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("nuevo-servicio-view.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            cargarDatos();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void abrirModalEdicion(Servicio servicio) {
        // Aquí podrías abrir el mismo FXML de "nuevo-servicio" pero pasando los datos
        System.out.println("Editando servicio: " + servicio.getNombre());
    }
}