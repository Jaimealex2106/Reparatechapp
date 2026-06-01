package com.reparatech.reparatech;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

public class PagosController {

    @FXML private TableView<Pago> tablaPagos;
    @FXML private TableColumn<Pago, String> colFecha, colOrden, colCliente, colMetodo;
    @FXML private TableColumn<Pago, Double> colMonto;
    @FXML private Label lblTotalRecaudado, lblEfectivo, lblTarjeta;

    private final ObservableList<Pago> listaPagos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colOrden.setCellValueFactory(new PropertyValueFactory<>("orden"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("cliente"));
        colMetodo.setCellValueFactory(new PropertyValueFactory<>("metodo"));
        colMonto.setCellValueFactory(new PropertyValueFactory<>("monto"));

        cargarDatos();
    }


    private void cargarDatos() {
        listaPagos.clear();
        double total = 0, efectivo = 0, tarjeta = 0;

        // La consulta ahora pasa por la tabla Equipos para llegar a Clientes
        String sql = "SELECT p.Fecha, p.ID_Orden, c.nombre, p.Metodo, p.Monto " +
                "FROM Pagos p " +
                "INNER JOIN Ordenes_Servicio o ON p.ID_Orden = o.ID_Orden " +
                "INNER JOIN Equipos e ON o.ID_Equipo = e.ID_Equipo " +
                "INNER JOIN Clientes c ON e.ID_Cliente = c.ID_Cliente";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                double monto = rs.getDouble("Monto");
                String metodo = rs.getString("Metodo");

                listaPagos.add(new Pago(
                        rs.getString("Fecha"),
                        "ORD-" + rs.getInt("ID_Orden"),
                        rs.getString("nombre"),
                        metodo,
                        monto
                ));

                total += monto;
                if (metodo != null) {
                    if (metodo.equalsIgnoreCase("Efectivo")) efectivo += monto;
                    if (metodo.equalsIgnoreCase("Tarjeta")) tarjeta += monto;
                }
            }

            tablaPagos.setItems(listaPagos);
            lblTotalRecaudado.setText("$" + String.format("%.2f", total));
            lblEfectivo.setText("$" + String.format("%.2f", efectivo));
            lblTarjeta.setText("$" + String.format("%.2f", tarjeta));

        } catch (SQLException e) {
            System.err.println("Error al cargar pagos: " + e.getMessage());
            e.printStackTrace();
        }
    }
}