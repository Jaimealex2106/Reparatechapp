package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import java.sql.*;

public class DashboardController {

    @FXML private Label lblRecibidos, lblEnProceso, lblListos, lblIngresos;
    @FXML private Label lblActTotal, lblActEntregadas, lblActRepuestos;
    @FXML private VBox vboxOrdenesRecientes, vboxAlertas;

    public void initialize() {
        cargarMetricas();
        cargarOrdenesRecientes();
        cargarAlertasStock();
    }

    private void cargarMetricas() {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio WHERE Estado = 'Recibido') as Recibidos, " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio WHERE Estado IN ('Diagnóstico', 'En Proceso', 'Esperando Repuesto')) as Proceso, " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio WHERE Estado = 'Listo') as Listos, " +
                "(SELECT ISNULL(SUM(Monto), 0) FROM Pagos) as Ingresos, " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio) as Total, " +
                "(SELECT COUNT(*) FROM Ordenes_Servicio WHERE Estado = 'Entregado') as Entregados, " +
                "(SELECT COUNT(*) FROM Inventario) as Repuestos";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                lblRecibidos.setText(String.valueOf(rs.getInt("Recibidos")));
                lblEnProceso.setText(String.valueOf(rs.getInt("Proceso")));
                lblListos.setText(String.valueOf(rs.getInt("Listos")));
                lblIngresos.setText("$" + String.format("%.2f", rs.getDouble("Ingresos")));

                lblActTotal.setText(String.valueOf(rs.getInt("Total")));
                lblActEntregadas.setText(String.valueOf(rs.getInt("Entregados")));
                lblActRepuestos.setText(String.valueOf(rs.getInt("Repuestos")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void cargarOrdenesRecientes() {
        vboxOrdenesRecientes.getChildren().clear();
        String sql = "SELECT TOP 6 o.ID_Orden, c.nombre, e.Modelo, o.Estado " +
                "FROM Ordenes_Servicio o " +
                "JOIN Equipos e ON o.ID_Equipo = e.ID_Equipo " +
                "JOIN Clientes c ON e.ID_Cliente = c.ID_Cliente " +
                "ORDER BY o.ID_Orden DESC";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                HBox fila = crearFilaOrden(
                        "ORD-" + rs.getInt("ID_Orden"),
                        rs.getString("nombre") + " — " + rs.getString("Modelo"),
                        rs.getString("Estado")
                );
                vboxOrdenesRecientes.getChildren().add(fila);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private HBox crearFilaOrden(String id, String info, String estado) {
        HBox hbox = new HBox(15);
        hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        hbox.setStyle("-fx-padding: 10; -fx-border-color: #f1f5f9; -fx-border-width: 0 0 1 0;");

        VBox detalles = new VBox(2);
        Label lblId = new Label(id);
        lblId.setStyle("-fx-font-weight: bold;");
        Label lblInfo = new Label(info);
        lblInfo.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        detalles.getChildren().addAll(lblId, lblInfo);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblEstado = new Label(estado);
        String color = switch (estado) {
            case "Recibido" -> "#dbeafe; -fx-text-fill: #1e40af;";
            case "Listo" -> "#dcfce7; -fx-text-fill: #166534;";
            case "Esperando Repuesto" -> "#ffedd5; -fx-text-fill: #9a3412;";
            default -> "#f1f5f9; -fx-text-fill: #475569;";
        };
        lblEstado.setStyle("-fx-background-color: " + color + "; -fx-padding: 5 12; -fx-background-radius: 15; -fx-font-size: 11px; -fx-font-weight: bold;");

        hbox.getChildren().addAll(detalles, spacer, lblEstado);
        return hbox;
    }

    private void cargarAlertasStock() {
        vboxAlertas.getChildren().clear();
        String sql = "SELECT Nombre_Pieza, Stock_Actual FROM Inventario WHERE Stock_Actual <= Stock_Minimo";

        try (Connection conn = ConexionDB.obtenerConexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            StringBuilder sb = new StringBuilder();
            int count = 0;
            while (rs.next()) {
                sb.append(rs.getString("Nombre_Pieza")).append(": ").append(rs.getInt("Stock_Actual")).append(" uds.\n");
                count++;
            }

            if (count > 0) {
                VBox alerta = new VBox(5);
                alerta.setStyle("-fx-background-color: #fef2f2; -fx-border-color: #fee2e2; -fx-padding: 15; -fx-background-radius: 10;");
                Label tit = new Label(count + " repuesto(s) con stock bajo");
                tit.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");
                Label desc = new Label(sb.toString());
                desc.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 11px;");
                alerta.getChildren().addAll(tit, desc);
                vboxAlertas.getChildren().add(alerta);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}