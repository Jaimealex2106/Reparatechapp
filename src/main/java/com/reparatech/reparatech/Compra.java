package com.reparatech.reparatech;

import java.time.LocalDate;

public class Compra {
    private int id;
    private String proveedor;
    private String estado;
    private double total;
    private LocalDate fechaOrden;
    private LocalDate fechaEsperada;
    private LocalDate fechaRecibida; // ¡NUEVO CAMPO!
    private String articulos;

    public Compra(int id, String proveedor, String estado, double total, LocalDate fechaOrden, LocalDate fechaEsperada, LocalDate fechaRecibida, String articulos) {
        this.id = id;
        this.proveedor = proveedor;
        this.estado = estado;
        this.total = total;
        this.fechaOrden = fechaOrden;
        this.fechaEsperada = fechaEsperada;
        this.fechaRecibida = fechaRecibida; // ASIGNACIÓN
        this.articulos = articulos;
    }

    // Getters necesarios para PropertyValueFactory
    public int getId() { return id; }
    public String getProveedor() { return proveedor; }
    public String getEstado() { return estado; }
    public double getTotal() { return total; }
    public String getTotalDisplay() { return String.format("$%.2f", total); }
    public LocalDate getFechaOrden() { return fechaOrden; }
    public LocalDate getFechaEsperada() { return fechaEsperada; }
    public LocalDate getFechaRecibida() { return fechaRecibida; } // ¡NUEVO GETTER!
    public String getArticulos() { return articulos; }
}