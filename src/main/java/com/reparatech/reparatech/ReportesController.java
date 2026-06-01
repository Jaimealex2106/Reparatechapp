package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import java.sql.*;

public class ReportesController {

    @FXML private Label lblIngresosTotales, lblTotalOrdenes, lblEntregadas, lblTotalRepuestos;
    @FXML private BarChart<String, Number> barChartIngresos;
    @FXML private BarChart<Number, String> barChartRepuestos;
    @FXML private PieChart pieChartEstados;

    public void initialize() {
        cargarEstadisticasGenerales();
        cargarGraficaEstados();
        cargarGraficaIngresosMensuales();
        cargarRepuestosMasUsados();
    }

    private void cargarEstadisticasGenerales() {
        String sql = "SELECT " +
                "(SELECT ISNULL(SUM(Monto), 0) FROM Pagos) as Ingresos, " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio) as Total, " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio WHERE Estado = 'Entregado') as Entregadas, " +
                "(SELECT ISNULL(SUM(Cantidad), 0) FROM Detalle_Orden_Repuestos) as Repuestos";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                lblIngresosTotales.setText("$" + String.format("%.2f", rs.getDouble("Ingresos")));
                lblTotalOrdenes.setText(String.valueOf(rs.getInt("Total")));
                lblEntregadas.setText(String.valueOf(rs.getInt("Entregadas")));
                lblTotalRepuestos.setText(String.valueOf(rs.getInt("Repuestos")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void cargarGraficaEstados() {
        String sql = "SELECT Estado, COUNT(*) as Cantidad FROM Ordenes_Servicio GROUP BY Estado";
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                pieChartEstados.getData().add(new PieChart.Data(rs.getString("Estado"), rs.getInt("Cantidad")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void cargarGraficaIngresosMensuales() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        String sql = "SELECT FORMAT(Fecha, 'yyyy-MM') as Mes, SUM(Monto) as Total " +
                "FROM Pagos GROUP BY FORMAT(Fecha, 'yyyy-MM') ORDER BY Mes";
        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                series.getData().add(new XYChart.Data<>(rs.getString("Mes"), rs.getDouble("Total")));
            }
            barChartIngresos.getData().add(series);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void cargarRepuestosMasUsados() {
        barChartRepuestos.getData().clear();
        XYChart.Series<Number, String> series = new XYChart.Series<>();

        // Consulta corregida con 'Inventario' y 'Nombre_Pieza'
        String sql = "SELECT TOP 5 i.Nombre_Pieza, SUM(dor.Cantidad) as Total " +
                "FROM Detalle_Orden_Repuestos dor " +
                "INNER JOIN Inventario i ON dor.ID_Repuesto = i.ID_Repuesto " +
                "GROUP BY i.Nombre_Pieza " +
                "ORDER BY Total DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nombre = rs.getString("Nombre_Pieza");
                int total = rs.getInt("Total");

                // Agregamos a la serie (Valor, Categoría)
                series.getData().add(new XYChart.Data<>(total, nombre));
            }

            barChartRepuestos.getData().add(series);

        } catch (SQLException e) {
            System.err.println("Error en la gráfica de repuestos: " + e.getMessage());
            e.printStackTrace();
        }
    }
}