package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

public class NuevoEquipoController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private ComboBox<String> cmbCliente;
    @FXML private TextField txtSerie;

    private Equipo equipoAEditar;
    private boolean esEdicion = false;

    @FXML
    public void initialize() {
        // Llenar tipos de equipo
        cmbTipo.setItems(FXCollections.observableArrayList(
                "Laptop", "Smartphone", "Desktop", "Tablet", "Impresora", "Consola", "Otro"
        ));

        // Cargar clientes desde la BD
        cargarClientesEnCombo();
    }

    private void cargarClientesEnCombo() {
        // Se usa la columna 'Nombre' según tu esquema de base de datos
        String sql = "SELECT Nombre FROM Clientes ORDER BY Nombre ASC";
        try (Connection con = ConexionDB.obtenerConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                cmbCliente.getItems().add(rs.getString("Nombre"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Prepara la ventana con los datos del equipo seleccionado para editar.
     * Resuelve el error de NullPointerException al asegurar que los campos existan.
     */
    public void setEquipo(Equipo equipo) {
        this.equipoAEditar = equipo;
        this.esEdicion = true;

        if (equipo != null) {
            cmbTipo.setValue(equipo.getTipo());
            txtMarca.setText(equipo.getMarca());
            txtModelo.setText(equipo.getModelo()); // Carga el modelo por separado
            cmbCliente.setValue(equipo.getCliente());
            txtSerie.setText(equipo.getSerie());
        }
    }

    @FXML
    private void guardarEquipo() {
        String tipo = cmbTipo.getValue();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String clienteNombre = cmbCliente.getValue();
        String serie = txtSerie.getText();

        // Validación de campos obligatorios
        if (tipo == null || marca.isEmpty() || modelo.isEmpty() || clienteNombre == null) {
            mostrarAlerta("Campos incompletos", "Por favor completa todos los campos.");
            return;
        }

        int idCliente = obtenerIdClientePorNombre(clienteNombre);
        if (idCliente == -1) {
            mostrarAlerta("Error", "No se encontró el ID del cliente.");
            return;
        }

        // SQL ajustado para separar Marca y Modelo
        String sql;
        if (esEdicion) {
            sql = "UPDATE Equipos SET ID_Cliente = ?, Tipo = ?, Marca = ?, Modelo = ?, No_Serie_IMEI = ? WHERE ID_Equipo = ?";
        } else {
            sql = "INSERT INTO Equipos (ID_Cliente, Tipo, Marca, Modelo, No_Serie_IMEI) VALUES (?, ?, ?, ?, ?)";
        }

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            ps.setString(2, tipo);
            ps.setString(3, marca);
            ps.setString(4, modelo);
            ps.setString(5, serie);

            if (esEdicion) {
                // Se usa getId() definido en la clase Equipo
                ps.setInt(6, equipoAEditar.getId());
            }

            ps.executeUpdate();
            mostrarAlerta("Éxito", "Equipo guardado correctamente.");
            cerrarVentana();

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error SQL", e.getMessage());
        }
    }

    private int obtenerIdClientePorNombre(String nombre) {
        String sql = "SELECT ID_Cliente FROM Clientes WHERE Nombre = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("ID_Cliente");
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        if (txtMarca.getScene() != null) {
            Stage stage = (Stage) txtMarca.getScene().getWindow();
            stage.close();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}