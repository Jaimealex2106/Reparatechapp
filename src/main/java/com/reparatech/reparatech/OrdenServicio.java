package com.reparatech.reparatech;

import java.sql.Timestamp;

public class OrdenServicio {
    private int id;
    private String folio;
    private String cliente;
    private String equipo;
    private String estado;
    private String prioridad; // Campo visual basado en lógica de negocio
    private double total;
    private Timestamp fechaIngreso;

    public OrdenServicio(int id, String folio, String cliente, String equipo, String estado, double total, Timestamp fechaIngreso) {
        this.id = id;
        this.folio = folio;
        this.cliente = cliente;
        this.equipo = equipo;
        this.estado = estado;
        this.total = total;
        this.fechaIngreso = fechaIngreso;
    }

    // Getters
    public int getId() { return id; }
    public String getFolio() { return folio; }
    public String getCliente() { return cliente; }
    public String getEquipo() { return equipo; }
    public String getEstado() { return estado; }
    public double getTotal() { return total; }
    public Timestamp getFechaIngreso() { return fechaIngreso; }

    // Método para mostrar el total formateado en la tabla
    public String getTotalFormateado() { return String.format("$%,.2f", total); }
}