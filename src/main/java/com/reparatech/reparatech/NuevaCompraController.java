package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;

public class NuevaCompraController {
    @FXML private ComboBox<String> cmbProveedor;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<ProductoCombo> cmbArticulo;
    @FXML private DatePicker dpFechaOrden;
    @FXML private DatePicker dpFechaEsperada;
    @FXML private DatePicker dpFechaRecibida; // ¡AGREGADO!
    @FXML private TextField txtArticuloCantidad, txtArticuloCosto, txtTotal;
    @FXML private TextArea txtNotas; // Asegúrate de tenerlo si lo usas en el FXML

    @FXML
    public void initialize() {
        cmbEstado.getItems().addAll("Pendiente", "Recibido", "Cancelado");
        cmbEstado.setValue("Pendiente");
        dpFechaOrden.setValue(LocalDate.now());

        cargarProveedores();
        cargarProductos();

        // Listeners para calcular el total automáticamente
        txtArticuloCantidad.textProperty().addListener((obs, old, newVal) -> calcularTotal());
        txtArticuloCosto.textProperty().addListener((obs, old, newVal) -> calcularTotal());

        // Opcional: Deshabilitar Fecha Recibida si el estado es "Pendiente"
        dpFechaRecibida.disableProperty().bind(cmbEstado.valueProperty().isNotEqualTo("Recibido"));
    }

    private void cargarProveedores() {
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT Nombre FROM Proveedores")) {
            while (rs.next()) {
                cmbProveedor.getItems().add(rs.getString("Nombre"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarProductos() {
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT ID_Repuesto, Nombre_Pieza FROM Inventario")) {
            while (rs.next()) {
                cmbArticulo.getItems().add(new ProductoCombo(
                        rs.getInt("ID_Repuesto"),
                        rs.getString("Nombre_Pieza")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void calcularTotal() {
        try {
            double cant = txtArticuloCantidad.getText().isEmpty() ? 0 : Double.parseDouble(txtArticuloCantidad.getText().replace(",", "."));
            double costo = txtArticuloCosto.getText().isEmpty() ? 0 : Double.parseDouble(txtArticuloCosto.getText().replace(",", "."));
            txtTotal.setText(String.format("%.2f", cant * costo));
        } catch (NumberFormatException e) {
            txtTotal.setText("0.00");
        }
    }

    @FXML
    private void crearOrden() {
        ProductoCombo productoSeleccionado = cmbArticulo.getValue();

        if (cmbProveedor.getValue() == null || productoSeleccionado == null || txtArticuloCantidad.getText().isEmpty()) {
            mostrarAlerta("Campos Incompletos", "Por favor selecciona un proveedor, un artículo y la cantidad.");
            return;
        }

        // 1. SQL ACTUALIZADO: Incluye Fecha_Recibida
        String sqlCompra = "INSERT INTO Ordenes_Compra (ID_Proveedor, Estado, Total, Fecha_Pedido, FechaEsperada, Fecha_Recibida) VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO Detalle_Compra (ID_Compra, ID_Repuesto, Cantidad, Subtotal) VALUES (?, ?, ?, ?)";
        String sqlUpdateStock = "UPDATE Inventario SET Stock_Actual = Stock_Actual + ? WHERE ID_Repuesto = ?";

        try (Connection conn = ConexionDB.obtenerConexion()) {
            conn.setAutoCommit(false);

            try {
                // Obtener ID del Proveedor
                int idProv = 0;
                try (PreparedStatement psP = conn.prepareStatement("SELECT ID_Proveedor FROM Proveedores WHERE Nombre = ?")) {
                    psP.setString(1, cmbProveedor.getValue());
                    ResultSet rsP = psP.executeQuery();
                    if (rsP.next()) idProv = rsP.getInt(1);
                }

                // 2. Insertar Cabecera de la Orden
                int idCompraGenerado = 0;
                try (PreparedStatement psC = conn.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS)) {
                    psC.setInt(1, idProv);
                    psC.setString(2, cmbEstado.getValue());
                    psC.setDouble(3, Double.parseDouble(txtTotal.getText().replace(",", ".")));
                    psC.setDate(4, Date.valueOf(dpFechaOrden.getValue()));

                    // Fecha Esperada
                    if (dpFechaEsperada.getValue() != null) {
                        psC.setDate(5, Date.valueOf(dpFechaEsperada.getValue()));
                    } else {
                        psC.setNull(5, Types.DATE);
                    }

                    // --- LÓGICA DE FECHA RECIBIDA ---
                    if ("Recibido".equals(cmbEstado.getValue())) {
                        // Si no eligió fecha, ponemos la de hoy
                        LocalDate fechaR = (dpFechaRecibida.getValue() != null) ? dpFechaRecibida.getValue() : LocalDate.now();
                        psC.setDate(6, Date.valueOf(fechaR));
                    } else {
                        psC.setNull(6, Types.DATE);
                    }

                    psC.executeUpdate();

                    ResultSet keys = psC.getGeneratedKeys();
                    if (keys.next()) idCompraGenerado = keys.getInt(1);
                }

                // 3. Insertar Detalle
                int cantidad = Integer.parseInt(txtArticuloCantidad.getText());
                if (idCompraGenerado > 0) {
                    try (PreparedStatement psD = conn.prepareStatement(sqlDetalle)) {
                        psD.setInt(1, idCompraGenerado);
                        psD.setInt(2, productoSeleccionado.getId());
                        psD.setInt(3, cantidad);
                        psD.setDouble(4, Double.parseDouble(txtTotal.getText().replace(",", ".")));
                        psD.executeUpdate();
                    }
                }

                // 4. Actualizar Stock si ya se recibió
                if ("Recibido".equals(cmbEstado.getValue())) {
                    try (PreparedStatement psS = conn.prepareStatement(sqlUpdateStock)) {
                        psS.setInt(1, cantidad);
                        psS.setInt(2, productoSeleccionado.getId());
                        psS.executeUpdate();
                    }
                }

                conn.commit();
                cancelar();

            } catch (Exception ex) {
                conn.rollback();
                ex.printStackTrace();
                mostrarAlerta("Error de BD", "No se pudo guardar: " + ex.getMessage());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void cancelar() {
        Stage stage = (Stage) cmbEstado.getScene().getWindow();
        stage.close();
    }
}