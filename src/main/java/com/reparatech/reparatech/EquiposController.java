package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import javafx.scene.control.TableCell;
import javafx.scene.control.Button;


public class EquiposController {

    @FXML private TableView<Equipo> tablaEquipos;
    @FXML private TableColumn<Equipo, String> colTipo, colMarca, colModelo, colCliente, colSerie;
    @FXML private TableColumn<Equipo, Void> colAcciones;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotalEquipos; // Asegúrate de tener este fx:id en tu FXML


    private final ObservableList<Equipo> listaEquipos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Mapeo de columnas con la clase Equipo
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colSerie.setCellValueFactory(new PropertyValueFactory<>("serie"));

        configurarAcciones();
        cargarDesdeSQL();

        // Buscador inteligente corregido para evitar NullPointer en marcas/modelos nulos
        FilteredList<Equipo> filtro = new FilteredList<>(listaEquipos, p -> true);
        txtBuscar.textProperty().addListener((obs, old, newValue) -> {
            filtro.setPredicate(equipo -> {
                if (newValue == null || newValue.isBlank()) return true;
                String lower = newValue.toLowerCase();

                return (equipo.getMarca() != null && equipo.getMarca().toLowerCase().contains(lower)) ||
                        (equipo.getModelo() != null && equipo.getModelo().toLowerCase().contains(lower)) ||
                        (equipo.getCliente() != null && equipo.getCliente().toLowerCase().contains(lower)) ||
                        (equipo.getSerie() != null && equipo.getSerie().toLowerCase().contains(lower));
            });
        });
        tablaEquipos.setItems(filtro);
    }

    private void configurarAcciones() {
        colAcciones.setCellFactory(param -> new TableCell<>() {
            private final Button btnVer = new Button("👁");
            private final Button btnEditar = new Button("✎");
            private final Button btnEliminar = new Button("🗑");
            private final HBox container = new HBox(10, btnVer, btnEditar, btnEliminar);

            {
                // Estilos
                btnVer.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-text-fill: #0f172a;");
                btnEditar.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-text-fill: #475569;");
                btnEliminar.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-text-fill: #ef4444;");

                // Acción Ver (Detalles)
                btnVer.setOnAction(e -> {
                    Equipo equipo = getTableView().getItems().get(getIndex());
                    verDetalles(equipo);
                });

                // Acción Editar
                btnEditar.setOnAction(e -> {
                    Equipo equipo = getTableView().getItems().get(getIndex());
                    abrirFormularioEdicion(equipo);
                });

                // Acción Eliminar
                btnEliminar.setOnAction(e -> {
                    Equipo equipo = getTableView().getItems().get(getIndex());
                    confirmarEliminacion(equipo);
                });

                container.setStyle("-fx-alignment: CENTER;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    @FXML
    private void cargarDesdeSQL() {
        listaEquipos.clear();
        String query = "SELECT e.ID_Equipo, e.Tipo, e.Marca, e.Modelo, c.Nombre as Cliente, e.No_Serie_IMEI " +
                "FROM Equipos e " +
                "JOIN Clientes c ON e.ID_Cliente = c.ID_Cliente";

        try (Connection con = ConexionDB.obtenerConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                listaEquipos.add(new Equipo(
                        rs.getInt("ID_Equipo"),
                        rs.getString("Tipo"),
                        rs.getString("Marca"),
                        rs.getString("Modelo"),
                        rs.getString("Cliente"),
                        rs.getString("No_Serie_IMEI")
                ));
            }

            // Actualizar contador si existe el Label
            if (lblTotalEquipos != null) {
                lblTotalEquipos.setText(listaEquipos.size() + " equipos registrados");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void nuevoEquipo() {
        abrirFormularioEdicion(null); // Pasamos null para que sea "Nuevo"
    }

    private void confirmarEliminacion(Equipo equipo) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Eliminar Equipo");
        alert.setHeaderText("¿Estás seguro de eliminar este equipo?");
        // Corregido: Mostrar marca y modelo en el mismo mensaje
        alert.setContentText("Equipo: " + equipo.getMarca() + " " + equipo.getModelo());

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            String sql = "DELETE FROM Equipos WHERE ID_Equipo = ?";
            try (Connection con = ConexionDB.obtenerConexion();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, equipo.getId());
                ps.executeUpdate();
                cargarDesdeSQL();
            } catch (SQLException e) {
                e.printStackTrace();
                mostrarAlertaError("Error al eliminar", "No se puede eliminar el equipo porque tiene órdenes asociadas.");
            }
        }
    }

    private void abrirFormularioEdicion(Equipo equipo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/reparatech/reparatech/nuevo-equipo-view.fxml"));
            Parent root = loader.load();

            NuevoEquipoController controller = loader.getController();
            if (equipo != null) {
                controller.setEquipo(equipo); // Modo Edición
            }

            Stage stage = new Stage();
            stage.setTitle(equipo == null ? "Registrar Nuevo Equipo" : "Editar Equipo");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            cargarDesdeSQL();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void verDetalles(Equipo equipo) {
        // Aquí llamarías a la ventana de detalles que diseñamos antes
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/reparatech/reparatech/detalle-equipo-view.fxml"));
            Parent root = loader.load();

            DetalleEquipoController controller = loader.getController();
            controller.setDatos(equipo);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Detalles del Equipo");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            mostrarAlertaError("Error", "No se pudo abrir la ventana de detalles.");
        }
    }

    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}