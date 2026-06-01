package com.reparatech.reparatech;

public class Repuesto {
    private int id;
    private String nombre, sku, categoria, ubicacion;
    private int stockActual, stockMinimo;
    private double costoUnitario, precioVenta;

    // Este constructor recibe los 9 campos que pide el controlador
    public Repuesto(int id, String nombre, String sku, String categoria, int stockActual,
                    int stockMinimo, double costoUnitario, double precioVenta, String ubicacion) {
        this.id = id;
        this.nombre = nombre;
        this.sku = sku;
        this.categoria = categoria;
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
        this.costoUnitario = costoUnitario;
        this.precioVenta = precioVenta;
        this.ubicacion = ubicacion;
    }

    // Getters para que el controlador pueda leer los datos
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getSku() { return sku; }
    public String getCategoria() { return categoria; }
    public int getStockActual() { return stockActual; }
    public int getStockMinimo() { return stockMinimo; }
    public double getCostoUnitario() { return costoUnitario; }
    public double getPrecioVenta() { return precioVenta; }
    public String getUbicacion() { return ubicacion; }

    // Método para mostrar el stock como "8 / mín 5"
    public String getStockDisplay() {
        return stockActual + " / mín " + stockMinimo;
    }
}