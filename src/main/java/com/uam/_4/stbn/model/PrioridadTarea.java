package com.uam._4.stbn.model;

/**
 * Enumeración para representar la prioridad de las tareas
 */
public enum PrioridadTarea {
    BAJA("Baja"),
    MEDIA("Media"),
    ALTA("Alta"),
    URGENTE("Urgente");

    private final String displayName;

    PrioridadTarea(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Information Expert - PrioridadTarea sabe su valor numérico para comparaciones
     */
    public int getValorNumerico() {
        return this.ordinal();
    }
}
