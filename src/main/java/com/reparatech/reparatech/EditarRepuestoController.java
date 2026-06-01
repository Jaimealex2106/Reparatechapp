package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EditarRepuestoController {
    // Estas anotaciones @FXML resuelven los errores de "cannot find symbol"
    @FXML private TextField txtNombre, txtSKU, txtStock, txtMinimo, txtCosto, txtPrecio, txtUbicacion;
    @FXML private ComboBox<String> cmbCategoria, cmbProveedor;

    private int idRepuestoActual = -1; // -1 indica que es un registro nuevo

    public void initData(Repuesto r) {
        if (r != null) {
            this.idRepuestoActual = r.getId();
            txtNombre.setText(r.getNombre());
            txtSKU.setText(r.getSku());
            txtStock.setText(String.valueOf(r.getStockActual()));
            txtMinimo.setText(String.valueOf(r.getStockMinimo()));

            // Corregido: Usamos los nombres de los métodos de tu clase Repuesto
            txtCosto.setText(String.valueOf(r.getCostoUnitario()));
            txtPrecio.setText(String.valueOf(r.getPrecioVenta()));
            txtUbicacion.setText(r.getUbicacion());

            if (cmbCategoria != null) cmbCategoria.setValue(r.getCategoria());
        }
    }

    @FXML
    private void guardarCambios() {
        // SQL dinámico: Si id es -1 hace INSERT, si no hace UPDATE
        String sql;
        if (idRepuestoActual == -1) {
            sql = "INSERT INTO Inventario (Nombre_Pieza, SKU, Categoria, Stock_Actual, Stock_Minimo, Costo_Unitario, Precio_Venta, Ubicacion) VALUES (?,?,?,?,?,?,?,?)";
        } else {
            sql = "UPDATE Inventario SET Nombre_Pieza=?, SKU=?, Categoria=?, Stock_Actual=?, Stock_Minimo=?, Costo_Unitario=?, Precio_Venta=?, Ubicacion=? WHERE ID_Repuesto=?";
        }

        try (Connection conn = ConexionDB.obtenerConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, txtNombre.getText());
            pstmt.setString(2, txtSKU.getText());
            pstmt.setString(3, cmbCategoria.getValue());
            pstmt.setInt(4, Integer.parseInt(txtStock.getText()));
            pstmt.setInt(5, Integer.parseInt(txtMinimo.getText()));
            pstmt.setDouble(6, Double.parseDouble(txtCosto.getText()));
            pstmt.setDouble(7, Double.parseDouble(txtPrecio.getText()));
            pstmt.setString(8, txtUbicacion.getText());

            if (idRepuestoActual != -1) {
                pstmt.setInt(9, idRepuestoActual);
            }

            pstmt.executeUpdate();

            // Cerrar la ventana al terminar
            cerrarVentana();

        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            // Aquí podrías mostrar una alerta de error al usuario
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtNombre.getScene().getWindow();
        stage.close();
    }
}
