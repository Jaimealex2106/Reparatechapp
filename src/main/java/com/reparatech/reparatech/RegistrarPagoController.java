package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

public class RegistrarPagoController {
    @FXML private TextField txtMonto;
    @FXML private ComboBox<String> cmbMetodo;
    @FXML private ComboBox<String> cmbTipo; // Añadido para manejar Anticipos/Abonos

    private int idOrden;
    private DetalleOrdenController parent;

    @FXML
    public void initialize() {
        // Llenamos los métodos de pago
        cmbMetodo.getItems().addAll("Efectivo", "Tarjeta", "Transferencia", "Depósito");
        cmbMetodo.setValue("Efectivo");

        // Llenamos los tipos de pago según tu base de datos
        cmbTipo.getItems().addAll("Anticipo", "Abono", "Liquidación", "Pago Total");
        cmbTipo.setValue("Anticipo");
    }

    public void initData(int idOrden, DetalleOrdenController parent) {
        this.idOrden = idOrden;
        this.parent = parent;
    }

    @FXML
    private void registrarPago() {
        String montoTexto = txtMonto.getText();

        if (montoTexto.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa un monto.");
            return;
        }

        try {
            double monto = Double.parseDouble(montoTexto);
            String metodo = cmbMetodo.getValue();
            String tipo = cmbTipo.getValue(); // Obtenemos el tipo seleccionado

            // SQL: ID_Orden, Monto, Metodo, Tipo, Fecha
            String sql = "INSERT INTO Pagos (ID_Orden, Monto, Metodo, Tipo, Fecha) VALUES (?, ?, ?, ?, GETDATE())";

            try (Connection con = ConexionDB.obtenerConexion();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, idOrden);
                ps.setDouble(2, monto);
                ps.setString(3, metodo);
                ps.setString(4, tipo); // Ahora guarda dinámicamente el tipo (Anticipo, etc.)

                ps.executeUpdate();

                // El refresco visual de la pantalla padre ocurre en DetalleOrdenController
                // gracias al método .showAndWait() que usamos al abrir esta ventana.
                cerrarVentana();

            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Monto inválido", "Ingresa un número válido para el monto.");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error de BD", "No se pudo registrar el pago. Verifica la conexión.");
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtMonto.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}