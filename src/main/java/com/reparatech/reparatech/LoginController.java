package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensaje;

    @FXML
    private void handleLogin() {
        String user = txtUsuario.getText();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Por favor, llena todos los campos.");
            return;
        }

        // CORRECCIÓN: Agregamos "Estado = 'Activo'" para mayor seguridad
        String sql = "SELECT ID_Usuario, Nombre, Tipo_Usuario FROM Usuarios WHERE Usuario = ? AND Pass_Hash = ? AND Estado = 'Activo'";

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user);
            ps.setString(2, pass);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Guardamos los datos en la sesión global
                SesionUsuario.setUsuario(
                        rs.getInt("ID_Usuario"),
                        rs.getString("Nombre"),
                        rs.getString("Tipo_Usuario")
                );

                // CORRECCIÓN AQUÍ: Llamamos al método sin argumentos
                abrirDashboard();
            } else {
                lblMensaje.setText("Usuario o contraseña incorrectos.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            lblMensaje.setText("Error de conexión con la base de datos.");
        }
    }

    // El método no necesita recibir el 'tipo' porque HelloController lo leerá de SesionUsuario
    private void abrirDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Stage stage = (Stage) txtUsuario.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("ReparaTech - Dashboard");
            stage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}