package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.util.Optional;

public class DetalleOrdenController {
    @FXML private Label lblFolio, lblEstadoBadge, lblSubHeader, lblCliente, lblEquipo, lblTotalSidebar;
    @FXML private Label lblPagado, lblSaldo;
    @FXML private ComboBox<String> cmbCambiarEstado;
    @FXML private TextField txtNuevaNota;
    @FXML private VBox vboxServicios, vboxRepuestos, vboxHistorial;

    private int idOrdenActual;

    @FXML
    public void initialize() {
        // Esto asegura que siempre veas las 6 opciones
        if (cmbCambiarEstado != null) {
            cmbCambiarEstado.getItems().clear();
            cmbCambiarEstado.getItems().addAll(
                    "Recibido", "Diagnóstico", "En Reparación",
                    "Esperando Repuesto", "Listo", "Entregado"
            );
        }
    }

    public void cargarDatos(OrdenServicio orden) {
        this.idOrdenActual = orden.getId();

        // Seteo de textos básicos
        if (lblFolio != null) lblFolio.setText(orden.getFolio());
        if (lblEstadoBadge != null) lblEstadoBadge.setText(orden.getEstado());
        if (lblSubHeader != null) lblSubHeader.setText(orden.getCliente() + " — " + orden.getEquipo());
        if (lblCliente != null) lblCliente.setText(orden.getCliente());
        if (lblEquipo != null) lblEquipo.setText(orden.getEquipo());

        // Carga de datos dinámicos
        actualizarResumenFinanciero();
        cargarHistorial();
        cargarServiciosAsociados();
        cargarRepuestosAsociados();
    }

    // --- LÓGICA DE PAGOS ---
    @FXML
    private void registrarPago() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/reparatech/reparatech/registrar-pago-view.fxml"));
            Parent root = loader.load();

            RegistrarPagoController controller = loader.getController();
            controller.initData(idOrdenActual, this);

            Stage stage = new Stage();
            stage.setTitle("Registrar Pago");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            // showAndWait detiene la ejecución aquí hasta que se cierra la ventana de pago
            stage.showAndWait();

            // Refrescamos los números inmediatamente al cerrar el modal
            actualizarResumenFinanciero();
            cargarHistorial(); // Para ver si el pago generó algún registro en historial
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la ventana de pagos.");
        }
    }

    public void actualizarResumenFinanciero() {
        // Calculamos el total sumando servicios + repuestos y restando los pagos
        String sql = "SELECT " +
                " (SELECT COALESCE(SUM(Precio), 0) FROM Detalle_Orden_Servicios WHERE ID_Orden = ?) + " +
                " (SELECT COALESCE(SUM(Precio), 0) FROM Detalle_Orden_Repuestos WHERE ID_Orden = ?) as TotalCalculado, " +
                " (SELECT COALESCE(SUM(Monto), 0) FROM Pagos WHERE ID_Orden = ?) as Pagado";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrdenActual);
            ps.setInt(2, idOrdenActual);
            ps.setInt(3, idOrdenActual);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double total = rs.getDouble("TotalCalculado");
                double pagado = rs.getDouble("Pagado");
                double saldo = total - pagado;

                // Actualizamos la UI
                if (lblTotalSidebar != null) lblTotalSidebar.setText("$" + String.format("%.2f", total));
                if (lblPagado != null) lblPagado.setText("$" + String.format("%.2f", pagado));
                if (lblSaldo != null) lblSaldo.setText("$" + String.format("%.2f", saldo));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- GESTIÓN DE SERVICIOS Y REPUESTOS ---
    @FXML
    public void cargarServiciosAsociados() {
        if (vboxServicios == null) return;
        vboxServicios.getChildren().clear();
        String sql = "SELECT s.Nombre, d.Precio FROM Detalle_Orden_Servicios d " +
                "JOIN Servicios s ON d.ID_Servicio = s.ID_Servicio WHERE d.ID_Orden = ?";
        ejecutarCargaDinamica(sql, vboxServicios);
        actualizarResumenFinanciero();
    }

    @FXML
    public void cargarRepuestosAsociados() {
        if (vboxRepuestos == null) return;
        vboxRepuestos.getChildren().clear();
        String sql = "SELECT i.Nombre_Pieza as Nombre, d.Precio FROM Detalle_Orden_Repuestos d " +
                "JOIN Inventario i ON d.ID_Repuesto = i.ID_Repuesto WHERE d.ID_Orden = ?";
        ejecutarCargaDinamica(sql, vboxRepuestos);
        actualizarResumenFinanciero();
    }

    private void ejecutarCargaDinamica(String sql, VBox contenedor) {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrdenActual);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                HBox fila = new HBox(10);
                Label nombre = new Label(rs.getString("Nombre"));
                Label precio = new Label("$" + String.format("%.2f", rs.getDouble("Precio")));
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                fila.getChildren().addAll(nombre, spacer, precio);
                fila.setStyle("-fx-padding: 8; -fx-border-color: #f3f4f6; -fx-border-width: 0 0 1 0;");
                contenedor.getChildren().add(fila);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- EVIDENCIAS ---
    @FXML
    private void subirEvidencia() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("Antes", "Antes", "Después");
        dialog.setTitle("Subir Evidencia");
        dialog.setHeaderText("¿Qué foto desea subir?");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(tipo -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Seleccionar Imagen");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg"));
            File file = fileChooser.showOpenDialog(lblFolio.getScene().getWindow());

            if (file != null) {
                guardarRutaFoto(tipo, file.getAbsolutePath());
            }
        });
    }

    private void guardarRutaFoto(String tipo, String ruta) {
        String columna = tipo.equals("Antes") ? "Foto_Antes" : "Foto_Despues";
        String sql = "UPDATE Ordenes_Servicio SET " + columna + " = ? WHERE ID_Orden = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ruta);
            ps.setInt(2, idOrdenActual);
            ps.executeUpdate();
            mostrarAlerta("Éxito", "Foto de " + tipo + " guardada correctamente.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- ESTADO E HISTORIAL ---
    @FXML
    private void actualizarEstadoOrden() {
        String nuevoEstado = cmbCambiarEstado.getValue();
        String nota = txtNuevaNota.getText();
        if (nuevoEstado == null) return;

        String sqlUpdate = "UPDATE Ordenes_Servicio SET Estado = ? WHERE ID_Orden = ?";
        String sqlHistorial = "INSERT INTO Historial_Ordenes (ID_Orden, Estado_Anterior, Estado_Nuevo, Nota, Fecha) VALUES (?, ?, ?, ?, GETDATE())";

        try (Connection con = ConexionDB.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sqlUpdate);
                 PreparedStatement psH = con.prepareStatement(sqlHistorial)) {

                ps.setString(1, nuevoEstado);
                ps.setInt(2, idOrdenActual);
                ps.executeUpdate();

                psH.setInt(1, idOrdenActual);
                psH.setString(2, lblEstadoBadge.getText());
                psH.setString(3, nuevoEstado);
                psH.setString(4, nota.isEmpty() ? "Cambio de estado manual" : nota);
                psH.executeUpdate();

                con.commit();
                lblEstadoBadge.setText(nuevoEstado);
                txtNuevaNota.clear();
                cargarHistorial();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarHistorial() {
        if (vboxHistorial == null) return;
        vboxHistorial.getChildren().clear();
        String sql = "SELECT Estado_Nuevo, Nota, Fecha FROM Historial_Ordenes WHERE ID_Orden = ? ORDER BY Fecha DESC";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idOrdenActual);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                VBox itemHistorial = new VBox(2);
                Label fechaEstado = new Label(rs.getTimestamp("Fecha") + " - " + rs.getString("Estado_Nuevo"));
                fechaEstado.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");

                Label nota = new Label(rs.getString("Nota"));
                nota.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
                nota.setWrapText(true);

                itemHistorial.getChildren().addAll(fechaEstado, nota);
                itemHistorial.setStyle("-fx-padding: 5; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");
                vboxHistorial.getChildren().add(itemHistorial);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void agregarServicio() {
        abrirModalSeleccion("/com/reparatech/reparatech/seleccionar-servicio-view.fxml", "Seleccionar Servicio", "Servicio");
    }

    @FXML
    private void agregarRepuesto() {
        abrirModalSeleccion("/com/reparatech/reparatech/seleccionar-repuesto-view.fxml", "Seleccionar Repuesto", "Repuesto");
    }

    private void abrirModalSeleccion(String fxml, String titulo, String tipo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            // IMPORTANTE: Primero cargamos el Parent para que se inicialicen los @FXML
            Parent root = loader.load();

            ModalSeleccionController controller = loader.getController();

            // Ahora que root ya se cargó, listElementos ya NO es null
            controller.initData(idOrdenActual, this, tipo);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML private void volver() { ((Stage) lblFolio.getScene().getWindow()).close(); }

    private void mostrarAlerta(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setHeaderText(null);
        a.setContentText(m);
        a.show();
    }
}