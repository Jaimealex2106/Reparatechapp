package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;

public class ModalSeleccionController {

    @FXML private ListView<String> listElementos;

    private int idOrden;
    private DetalleOrdenController parent;
    private String tipoModal; // "Servicio" o "Repuesto"

    public void initData(int idOrden, DetalleOrdenController parent, String tipo) {
        this.idOrden = idOrden;
        this.parent = parent;
        this.tipoModal = tipo;

        // Verificación de seguridad: Si listElementos es null, el FXML no está bien vinculado
        if (listElementos != null) {
            cargarElementos();
        } else {
            System.err.println("Error: No se pudo vincular la lista del FXML. Revisa el fx:id.");
        }
    }

    private void cargarElementos() {
        listElementos.getItems().clear();

        // Consulta dinámica según el tipo de modal
        String sql = tipoModal.equals("Servicio")
                ? "SELECT Nombre FROM Servicios"
                : "SELECT Nombre_Pieza FROM Inventario";

        try (Connection con = ConexionDB.obtenerConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                listElementos.getItems().add(rs.getString(1));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarAlerta("Error de BD", "No se pudieron cargar los datos de " + tipoModal);
        }
    }

    @FXML
    private void confirmarSeleccion() {
        String seleccionado = listElementos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        boolean esServicio = tipoModal.equals("Servicio");

        // 1. Configuración de Tablas
        String tablaDestino = esServicio ? "Detalle_Orden_Servicios" : "Detalle_Orden_Repuestos";
        String tablaOrigen = esServicio ? "Servicios" : "Inventario";

        // 2. Configuración de IDs y Búsqueda
        String columnaID = esServicio ? "ID_Servicio" : "ID_Repuesto";
        String nombreColumnaBusqueda = esServicio ? "Nombre" : "Nombre_Pieza";

        // 3. MAPEO DE PRECIOS (La clave de la solución)
        // Si es Servicio usa 'Precio_Base', si es Repuesto usa 'Precio_Venta'
        String columnaPrecioOrigen = esServicio ? "Precio_Base" : "Precio_Venta";

        // La consulta inserta en la columna 'Precio' de la tabla Detalle (destino)
        String sqlInsert = "INSERT INTO " + tablaDestino + " (ID_Orden, " + columnaID + ", Precio) " +
                "SELECT ?, " + columnaID + ", " + columnaPrecioOrigen + " " +
                "FROM " + tablaOrigen + " WHERE " + nombreColumnaBusqueda + " = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sqlInsert)) {

            ps.setInt(1, idOrden);
            ps.setString(2, seleccionado);
            ps.executeUpdate();

            // Refrescar la UI del padre
            if (esServicio) parent.cargarServiciosAsociados();
            else parent.cargarRepuestosAsociados();

            cerrarVentana();

        } catch (SQLException e) {
            // Manejo de duplicados para evitar que la app truene
            if (e.getErrorCode() == 2627 || e.getErrorCode() == 2601) {
                mostrarAlerta("Elemento Duplicado", "Este " + tipoModal.toLowerCase() + " ya existe en la orden.");
            } else {
                e.printStackTrace();
                mostrarAlerta("Error de Base de Datos", "No se pudo agregar: " + e.getMessage());
            }
        }
    }

    private void cerrarVentana() {
        if (listElementos != null && listElementos.getScene() != null) {
            ((Stage) listElementos.getScene().getWindow()).close();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}