package com.reparatech.reparatech;

import javafx.beans.property.*;

public class Pago {
    private final StringProperty fecha;
    private final StringProperty orden;
    private final StringProperty cliente;
    private final StringProperty metodo;
    private final DoubleProperty monto;

    public Pago(String fecha, String orden, String cliente, String metodo, double monto) {
        this.fecha = new SimpleStringProperty(fecha);
        this.orden = new SimpleStringProperty(orden);
        this.cliente = new SimpleStringProperty(cliente);
        this.metodo = new SimpleStringProperty(metodo);
        this.monto = new SimpleDoubleProperty(monto);
    }

    public StringProperty fechaProperty() { return fecha; }
    public StringProperty ordenProperty() { return orden; }
    public StringProperty clienteProperty() { return cliente; }
    public StringProperty metodoProperty() { return metodo; }
    public DoubleProperty montoProperty() { return monto; }
}