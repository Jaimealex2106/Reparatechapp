package com.reparatech.reparatech;

import javafx.beans.property.*;

public class Cliente {
    private final IntegerProperty id;
    private final StringProperty nombre, telefono, correo, direccion;

    public Cliente(int id, String nombre, String telefono, String correo, String direccion) {
        this.id = new SimpleIntegerProperty(id);
        this.nombre = new SimpleStringProperty(nombre);
        this.telefono = new SimpleStringProperty(telefono);
        this.correo = new SimpleStringProperty(correo);
        this.direccion = new SimpleStringProperty(direccion);
    }

    public int getId() { return id.get(); }
    public String getNombre() { return nombre.get(); }
    public String getTelefono() { return telefono.get(); }
    public String getCorreo() { return correo.get(); }
    public String getDireccion() { return direccion.get(); }

    public IntegerProperty idProperty() { return id; }
    public StringProperty nombreProperty() { return nombre; }
    public StringProperty telefonoProperty() { return telefono; }
    public StringProperty correoProperty() { return correo; }
    public StringProperty direccionProperty() { return direccion; }
}