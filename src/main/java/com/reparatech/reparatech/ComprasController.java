package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;

public class ComprasController {
    @FXML private TableView<Compra> tablaCompras;

    // ¡NUEVA COLUMNA AÑADIDA AQUÍ!
    @FXML private TableColumn<Compra, String> colProveedor, colEstado, colTotal, colFechaOrden, colFechaEsperada, colFechaRecibida, colArticulos;

    @FXML
    public void initialize() {
        colProveedor.setCellValueFactory(new PropertyValueFactory<>("proveedor"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalDisplay"));
        colFechaOrden.setCellValueFactory(new PropertyValueFactory<>("fechaOrden"));
        colFechaEsperada.setCellValueFactory(new PropertyValueFactory<>("fechaEsperada"));
        colFechaRecibida.setCellValueFactory(new PropertyValueFactory<>("fechaRecibida")); // ¡ENLACE NUEVO!
        colArticulos.setCellValueFactory(new PropertyValueFactory<>("articulos"));

        cargarDatosDeSQL();
    }

    public void cargarDatosDeSQL() {
        ObservableList<Compra> lista = FXCollections.observableArrayList();

        // ¡CONSULTA ACTUALIZADA PARA TRAER Fecha_Recibida!
        String sql = "SELECT c.ID_Compra, p.Nombre AS Proveedor, c.Estado, c.Total, c.Fecha_Pedido, c.FechaEsperada, c.Fecha_Recibida, " +
                "(SELECT STRING_AGG(inv.Nombre_Pieza, ', ') FROM Detalle_Compra d " +
                " JOIN Inventario inv ON d.ID_Repuesto = inv.ID_Repuesto WHERE d.ID_Compra = c.ID_Compra) AS Articulos " +
                "FROM Ordenes_Compra c JOIN Proveedores p ON c.ID_Proveedor = p.ID_Proveedor";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Date fP = rs.getDate("Fecha_Pedido");
                Date fE = rs.getDate("FechaEsperada");
                Date fR = rs.getDate("Fecha_Recibida"); // ¡CAPTURAMOS LA NUEVA FECHA!

                lista.add(new Compra(
                        rs.getInt("ID_Compra"),
                        rs.getString("Proveedor"),
                        rs.getString("Estado"),
                        rs.getDouble("Total"),
                        fP != null ? fP.toLocalDate() : null,
                        fE != null ? fE.toLocalDate() : null,
                        fR != null ? fR.toLocalDate() : null, // ¡PASAMOS LA NUEVA FECHA AL CONSTRUCTOR!
                        rs.getString("Articulos")
                ));
            }
            tablaCompras.setItems(lista);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void nuevaCompra() {
        abrirVentana("nueva-compra-view.fxml", "Nueva Orden de Compra");
        cargarDatosDeSQL();
    }

    @FXML
    private void nuevoProveedor() {
        abrirVentana("nuevo-proveedor-view.fxml", "Registrar Nuevo Proveedor");
    }

    private void abrirVentana(String fxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(titulo);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (IOException e) {
            System.err.println("Error al cargar la vista: " + fxml);
            e.printStackTrace();
        }
    }
}