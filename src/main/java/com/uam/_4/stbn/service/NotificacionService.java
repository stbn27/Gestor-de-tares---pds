package com.uam._4.stbn.service;

import com.uam._4.stbn.model.EstadoTarea;
import com.uam._4.stbn.model.Tarea;
import com.uam._4.stbn.model.TareaObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Servicio de notificaciones que implementa el patrón Observer.
 * Se encarga de manejar las notificaciones del sistema.
 */
@Service
@Slf4j
public class NotificacionService implements TareaObserver {

    @Override
    public void onCambioEstado(Tarea tarea, EstadoTarea estadoAnterior, EstadoTarea estadoNuevo) {
        String mensaje = String.format(
            "🔄 NOTIFICACIÓN: La tarea '%s' cambió de estado de '%s' a '%s'",
            tarea.getTitulo(),
            estadoAnterior.getDisplayName(),
            estadoNuevo.getDisplayName()
        );

        log.info(mensaje);

        // Simular notificación en consola
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println(mensaje);

        if (tarea.getUsuarioAsignado() != null) {
            System.out.printf("👤 Usuario asignado: %s%n", tarea.getUsuarioAsignado().getNombre());
        }

        System.out.printf("📋 Tablero: %s%n", tarea.getTablero().getNombre());
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public void onProximoVencimiento(Tarea tarea) {
        String mensaje = String.format(
            "⚠️ ALERTA: La tarea '%s' está próxima a vencer",
            tarea.getTitulo()
        );

        log.warn(mensaje);

        // Simular notificación urgente en consola
        System.out.println("🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨");
        System.out.println(mensaje);
        System.out.printf("📅 Fecha límite: %s%n", tarea.getFechaLimite());

        if (tarea.getUsuarioAsignado() != null) {
            System.out.printf("👤 Usuario responsable: %s%n", tarea.getUsuarioAsignado().getNombre());
        }

        System.out.printf("📋 Tablero: %s%n", tarea.getTablero().getNombre());
        System.out.println("🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨🚨");
    }

    /**
     * Método para enviar notificación personalizada
     */
    public void enviarNotificacionPersonalizada(String titulo, String mensaje) {
        log.info("Notificación personalizada: {} - {}", titulo, mensaje);
        System.out.println("📢 " + titulo + ": " + mensaje);
    }
}
