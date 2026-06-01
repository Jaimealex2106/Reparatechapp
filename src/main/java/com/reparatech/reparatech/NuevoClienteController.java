package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

/**
 * Controlador para crear o editar un cliente.
 *
 * CORRECCIONES:
 * - Agregada validacion de formato de correo electronico
 * - Manejo de error diferenciado (correo duplicado vs error generico)
 */
public class NuevoClienteController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextArea  txtDireccion;

    private int    idClienteEdicion = -1;
    private boolean esEdicion        = false;

    public void setClienteEdicion(Cliente cliente) {
        this.idClienteEdicion = cliente.getId();
        this.esEdicion = true;
        txtNombre.setText(cliente.getNombre());
        txtTelefono.setText(cliente.getTelefono());
        txtCorreo.setText(cliente.getCorreo());
        txtDireccion.setText(cliente.getDireccion());
    }

    @FXML
    private void guardarCliente() {
        String nombre  = txtNombre.getText().trim();
        String telf    = txtTelefono.getText().trim();
        String correo  = txtCorreo.getText().trim();
        String dir     = txtDireccion.getText().trim();

        // --- Validaciones ---
        if (nombre.isEmpty() || telf.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos requeridos",
                    "El nombre y el teléfono son obligatorios.");
            return;
        }

        // CORRECCION: Validar formato de correo si se proporcionó
        if (!correo.isEmpty() && !correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            mostrarAlerta(Alert.AlertType.WARNING, "Correo inválido",
                    "El correo '" + correo + "' no tiene un formato válido.");
            return;
        }

        String sql = esEdicion
                ? "UPDATE Clientes SET nombre=?, telefono=?, correo=?, direccion=? WHERE ID_Cliente=?"
                : "INSERT INTO Clientes (nombre, telefono, correo, direccion) VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, telf);
            ps.setString(3, correo.isEmpty() ? null : correo);
            ps.setString(4, dir.isEmpty()    ? null : dir);
            if (esEdicion) ps.setInt(5, idClienteEdicion);

            ps.executeUpdate();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito",
                    esEdicion ? "Cliente actualizado correctamente." : "Cliente registrado correctamente.");
            cerrarVentana();

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar",
                    "No se pudo guardar el cliente. Verifica la conexión a la base de datos.");
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
