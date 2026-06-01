package com.reparatech.reparatech;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import java.net.URL;
import javafx.scene.control.Button;

/**
 * Controlador principal de la shell de navegacion.
 *
 * CORRECCIONES:
 * - Corregido typo: "abirReportes" -> "abrirReportes"
 * - Unificado uso de ruta absoluta en cargarDashboard para consistencia
 * - Agrupados los metodos abrirX para mayor legibilidad
 */
public class HelloController {

    @FXML private Button btnCompras;
    @FXML private Button btnReportes;

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        if (!"Administrador".equals(SesionUsuario.getTipo())) {
            btnCompras.setVisible(false);
            btnReportes.setVisible(false);
            System.out.println("Acceso restringido para: " + SesionUsuario.getNombre());
        }

        cargarDashboard();
    }

    @FXML
    private void cargarDashboard() {
        cargarVista("/com/reparatech/reparatech/panel-view.fxml");
    }

    @FXML
    void abrirClientes(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/clientes-view.fxml");
    }

    @FXML
    void abrirEquipos(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/equipos-view.fxml");
    }

    @FXML
    void abrirOrdenes(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/ordenes-view.fxml");
    }

    @FXML
    void abrirInventario(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/inventario-view.fxml");
    }

    @FXML
    void abrirCompras(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/compras-view.fxml");
    }

    @FXML
    void abrirPagos(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/pagos-view.fxml");
    }

    @FXML
    void abrirServicios(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/servicios-view.fxml");
    }

    @FXML
    void abrirPanel(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/panel-view.fxml");
    }

    /**
     * CORRECCION: El metodo se llamaba "abirReportes" (typo).
     * Actualiza tambien el fx:id en hello-view.fxml si hace falta.
     */
    @FXML
    void abrirReportes(ActionEvent event) {
        cargarVista("/com/reparatech/reparatech/reportes-view.fxml");
    }

    // --- Utilitario de navegacion ---

    private void cargarVista(String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.err.println("[HelloController] FXML no encontrado: " + fxmlPath);
                return;
            }
            Parent node = new FXMLLoader(resource).load();
            contentArea.getChildren().setAll(node);
        } catch (IOException e) {
            System.err.println("[HelloController] Error al cargar " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
