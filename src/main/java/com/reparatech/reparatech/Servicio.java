package com.reparatech.reparatech;

public class Servicio {
    private int id;
    private String nombre;
    private double precioBase;

    public Servicio(int id, String nombre, double precioBase) {
        this.id = id;
        this.nombre = nombre;
        this.precioBase = precioBase;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecioBase() { return precioBase; }
}