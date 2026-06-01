package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador para crear una nueva Orden de Servicio.
 *
 * CORRECCIONES:
 * - Folio generado con milisegundos completos (sin division por 10000)
 *   para evitar colisiones en alta carga
 * - Double.parseDouble protegido con try-catch y mensaje al usuario
 * - Estados cargados desde el enum EstadoOrden
 */
public class NuevaOrdenController {

    @FXML private ComboBox<String> cmbCliente, cmbEquipo, cmbEstado, cmbPrioridad;
    @FXML private TextArea  txtDiagnostico, txtObservaciones;
    @FXML private TextField txtManoObra;

    private final Map<String, Integer> mapaClientes = new HashMap<>();
    private final Map<String, Integer> mapaEquipos  = new HashMap<>();

    @FXML
    public void initialize() {
        // CORRECCION: estados desde el enum, no Strings duplicados
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.nombres()));
        cmbEstado.setValue(EstadoOrden.RECIBIDO.nombre());
        cmbPrioridad.setItems(FXCollections.observableArrayList("Baja", "Normal", "Alta", "Urgente"));
        cmbPrioridad.setValue("Normal");
        cargarClientes();
    }

    private void cargarClientes() {
        String sql = "SELECT ID_Cliente, Nombre FROM Clientes ORDER BY Nombre ASC";
        try (Connection con = ConexionDB.obtenerConexion();
             Statement st  = con.createStatement();
             ResultSet rs  = st.executeQuery(sql)) {
            while (rs.next()) {
                String nombre = rs.getString("Nombre");
                cmbCliente.getItems().add(nombre);
                mapaClientes.put(nombre, rs.getInt("ID_Cliente"));
            }
        } catch (SQLException e) {
            mostrarError("Error", "No se pudieron cargar los clientes.");
            e.printStackTrace();
        }
    }

    @FXML
    private void cargarEquiposDelCliente() {
        cmbEquipo.getItems().clear();
        mapaEquipos.clear();
        String clienteSel = cmbCliente.getValue();
        if (clienteSel == null) return;

        String sql = "SELECT ID_Equipo, Marca, Modelo FROM Equipos WHERE ID_Cliente = ?";
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, mapaClientes.get(clienteSel));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String info = rs.getString("Marca") + " " + rs.getString("Modelo");
                    cmbEquipo.getItems().add(info);
                    mapaEquipos.put(info, rs.getInt("ID_Equipo"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void guardarOrden() {
        if (cmbEquipo.getValue() == null || cmbEstado.getValue() == null) {
            mostrarError("Campos requeridos", "Debes seleccionar al menos un equipo y un estado.");
            return;
        }

        // CORRECCION: parseo seguro de mano de obra
        double manoObra;
        try {
            String texto = txtManoObra.getText().trim();
            manoObra = texto.isEmpty() ? 0 : Double.parseDouble(texto);
            if (manoObra < 0) throw new NumberFormatException("Negativo");
        } catch (NumberFormatException e) {
            mostrarError("Valor inválido", "El costo de mano de obra debe ser un número positivo.");
            return;
        }

        // CORRECCION: folio con milisegundos completos evita colisiones
        String folio = "ORD-" + System.currentTimeMillis();

        String sql = "INSERT INTO Ordenes_Servicio "
                + "(ID_Equipo, ID_Usuario, Estado, Diagnostico, Observaciones, Costo_Mano_Obra, Total, Folio, Fecha_Ingreso) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, GETDATE())";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, mapaEquipos.get(cmbEquipo.getValue()));
            ps.setInt(2, 1); // TODO: reemplazar con ID del usuario logueado
            ps.setString(3, cmbEstado.getValue());
            ps.setString(4, txtDiagnostico.getText());
            ps.setString(5, txtObservaciones.getText());
            ps.setDouble(6, manoObra);
            ps.setDouble(7, manoObra);
            ps.setString(8, folio);

            ps.executeUpdate();
            mostrarInfo("Éxito", "Orden " + folio + " generada correctamente.");
            cancelar();

        } catch (SQLException e) {
            mostrarError("Error de base de datos", "No se pudo crear la orden: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML private void cancelar() { ((Stage) cmbCliente.getScene().getWindow()).close(); }

    private void mostrarError(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titulo); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    private void mostrarInfo(String titulo, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}