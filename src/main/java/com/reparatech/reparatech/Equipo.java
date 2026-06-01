package com.reparatech.reparatech;

public class Equipo {
    private int id;
    private String tipo, marca, modelo, cliente, serie;

    public Equipo(int id, String tipo, String marca, String modelo, String cliente, String serie) {
        this.id = id;
        this.tipo = tipo;
        this.marca = marca;
        this.modelo = modelo;
        this.cliente = cliente;
        this.serie = serie;
    }

    // Getters necesarios para PropertyValueFactory y el controlador
    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public String getCliente() { return cliente; }
    public String getSerie() { return serie; }
}