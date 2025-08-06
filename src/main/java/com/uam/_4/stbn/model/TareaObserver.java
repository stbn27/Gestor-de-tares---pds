package com.uam._4.stbn.model;

/**
 * Interfaz para implementar el patrón Observer.
 * Los observadores serán notificados de cambios en las tareas.
 */
public interface TareaObserver {

    /**
     * Notifica cuando una tarea cambia de estado
     */
    void onCambioEstado(Tarea tarea, EstadoTarea estadoAnterior, EstadoTarea estadoNuevo);

    /**
     * Notifica cuando una tarea está próxima a vencer
     */
    void onProximoVencimiento(Tarea tarea);
}
