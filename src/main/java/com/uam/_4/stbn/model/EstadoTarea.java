package com.uam._4.stbn.model;

/**
 * Enumeración que representa los estados de una tarea.
 * Aplicando patrón State - cada estado tiene comportamientos específicos.
 */
public enum EstadoTarea {
    NUEVA("Nueva"),
    EN_PROGRESO("En Progreso"),
    BLOQUEADA("Bloqueada"),
    COMPLETADA("Completada");

    private final String displayName;

    EstadoTarea(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Information Expert - EstadoTarea sabe qué transiciones son válidas
     */
    public boolean puedeTransicionarA(EstadoTarea nuevoEstado) {
        return switch (this) {
            case NUEVA -> nuevoEstado == EN_PROGRESO || nuevoEstado == BLOQUEADA;
            case EN_PROGRESO -> nuevoEstado == COMPLETADA || nuevoEstado == BLOQUEADA;
            case BLOQUEADA -> nuevoEstado == EN_PROGRESO || nuevoEstado == COMPLETADA;
            case COMPLETADA -> false; // Una tarea completada no puede cambiar de estado
        };
    }

    /**
     * Information Expert - EstadoTarea sabe si es un estado activo
     */
    public boolean esEstadoActivo() {
        return this != COMPLETADA;
    }
}
