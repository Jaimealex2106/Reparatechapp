package com.reparatech.reparatech;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DetalleEquipoController {
    @FXML private Label lblTipo, lblMarca, lblModelo, lblSerie, lblCliente;

    public void setDatos(Equipo equipo) {
        lblTipo.setText(equipo.getTipo());
        lblMarca.setText(equipo.getMarca());
        lblModelo.setText(equipo.getModelo());
        lblSerie.setText(equipo.getSerie());
        lblCliente.setText(equipo.getCliente());
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) lblTipo.getScene().getWindow();
        stage.close();
    }
}