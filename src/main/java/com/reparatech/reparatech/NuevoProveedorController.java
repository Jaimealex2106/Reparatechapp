package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class NuevoProveedorController {
    @FXML private TextField txtNombre, txtTelefono, txtCorreo;

    @FXML
    private void guardar() {
        String sql = "INSERT INTO Proveedores (Nombre, Telefono, Correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtNombre.getText());
            ps.setString(2, txtTelefono.getText());
            ps.setString(3, txtCorreo.getText());

            ps.executeUpdate();
            cerrar();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}