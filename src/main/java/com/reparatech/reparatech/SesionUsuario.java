package com.reparatech.reparatech;

public class SesionUsuario {
    private static int idUsuario;
    private static String nombre;
    private static String tipo;

    public static void setUsuario(int id, String nom, String t) {
        idUsuario = id;
        nombre = nom;
        tipo = t;
    }

    public static String getNombre() { return nombre; }
    public static int getIdUsuario() { return idUsuario; }
    public static String getTipo() { return tipo; }
}