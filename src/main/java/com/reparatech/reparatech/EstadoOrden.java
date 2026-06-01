package com.reparatech.reparatech;

/**
 * Estados posibles de una Orden de Servicio.
 *
 * NUEVO: Centraliza los 6 estados para evitar typos y duplicacion.
 * Usar este enum en OrdenesController, DetalleOrdenController,
 * DashboardController y NuevaOrdenController en lugar de Strings literales.
 *
 * Uso: EstadoOrden.RECIBIDO.nombre() devuelve "Recibido"
 */
public enum EstadoOrden {
    RECIBIDO       ("Recibido"),
    DIAGNOSTICO    ("Diagnóstico"),
    EN_REPARACION  ("En Reparación"),
    ESPERANDO      ("Esperando Repuesto"),
    LISTO          ("Listo"),
    ENTREGADO      ("Entregado");

    private final String nombre;

    EstadoOrden(String nombre) {
        this.nombre = nombre;
    }

    public String nombre() {
        return nombre;
    }

    /** Devuelve el color de fondo CSS para badges de estado. */
    public String colorFondo() {
        return switch (this) {
            case RECIBIDO      -> "#dbeafe";
            case DIAGNOSTICO,
                 EN_REPARACION -> "#fef3c7";
            case ESPERANDO     -> "#ffedd5";
            case LISTO         -> "#dcfce7";
            case ENTREGADO     -> "#e2e8f0";
        };
    }

    /** Devuelve el color de texto CSS para badges de estado. */
    public String colorTexto() {
        return switch (this) {
            case RECIBIDO      -> "#1e40af";
            case DIAGNOSTICO,
                 EN_REPARACION -> "#92400e";
            case ESPERANDO     -> "#9a3412";
            case LISTO         -> "#166534";
            case ENTREGADO     -> "#475569";
        };
    }

    /** Busca un EstadoOrden por su nombre en texto (util al leer de BD). */
    public static EstadoOrden desdeTexto(String texto) {
        for (EstadoOrden e : values()) {
            if (e.nombre.equalsIgnoreCase(texto)) return e;
        }
        return null;
    }

    /** Lista de nombres para poblar ComboBoxes. */
    public static String[] nombres() {
        EstadoOrden[] vals = values();
        String[] result = new String[vals.length];
        for (int i = 0; i < vals.length; i++) result[i] = vals[i].nombre();
        return result;
    }
}