package com.uam._4.stbn.service;

import com.uam._4.stbn.model.EstadoTarea;
import com.uam._4.stbn.model.Tarea;
import com.uam._4.stbn.model.Usuario;
import com.uam._4.stbn.repository.TareaRepository;
import com.uam._4.stbn.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar tareas.
 * Aplicando patrón Controller (GRASP) - Coordina las operaciones de Tarea.
 * Aplicando patrón State - Maneja los cambios de estado de las tareas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TareaService {

    private final TareaRepository tareaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;

    /**
     * Buscar tarea por ID
     */
    @Transactional(readOnly = true)
    public Optional<Tarea> buscarPorId(Long id) {
        return tareaRepository.findById(id);
    }

    /**
     * Cambiar estado de una tarea
     * Aplicando patrón State - El estado determina las transiciones válidas
     */
    public boolean cambiarEstadoTarea(Long tareaId, EstadoTarea nuevoEstado) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + tareaId));

        // Asegurar que el observador esté registrado
        tarea.agregarObservador(notificacionService);

        // Aplicando patrón State - la tarea maneja su propio cambio de estado
        boolean cambioExitoso = tarea.cambiarEstado(nuevoEstado);

        if (cambioExitoso) {
            tareaRepository.save(tarea);
            log.info("Estado de tarea cambiado: {} -> {}", tarea.getTitulo(), nuevoEstado.getDisplayName());
        } else {
            log.warn("Cambio de estado no válido para tarea: {} de {} a {}",
                    tarea.getTitulo(), tarea.getEstado(), nuevoEstado);
        }

        return cambioExitoso;
    }

    /**
     * Asignar tarea a un usuario
     */
    public void asignarTarea(Long tareaId, Long usuarioId) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + tareaId));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));

        // Aplicando Information Expert - Tarea sabe cómo asignarse
        tarea.asignarA(usuario);
        tareaRepository.save(tarea);

        log.info("Tarea '{}' asignada a usuario '{}'", tarea.getTitulo(), usuario.getNombreUsuario());
        notificacionService.enviarNotificacionPersonalizada(
            "Tarea Asignada",
            String.format("Se te asignó la tarea '%s'", tarea.getTitulo())
        );
    }

    /**
     * Establecer fecha límite para una tarea
     */
    public void establecerFechaLimite(Long tareaId, LocalDateTime fechaLimite) {
        Tarea tarea = tareaRepository.findById(tareaId)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + tareaId));

        tarea.setFechaLimite(fechaLimite);
        tarea.agregarObservador(notificacionService);
        tareaRepository.save(tarea);

        log.info("Fecha límite establecida para tarea '{}': {}", tarea.getTitulo(), fechaLimite);
    }

    /**
     * Obtener tareas de un usuario específico
     */
    @Transactional(readOnly = true)
    public List<Tarea> obtenerTareasDeUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));

        return tareaRepository.findByUsuarioAsignado(usuario);
    }

    /**
     * Obtener tareas por estado
     */
    @Transactional(readOnly = true)
    public List<Tarea> obtenerTareasPorEstado(EstadoTarea estado) {
        return tareaRepository.findByEstado(estado);
    }

    /**
     * Obtener tareas vencidas
     */
    @Transactional(readOnly = true)
    public List<Tarea> obtenerTareasVencidas() {
        return tareaRepository.findTareasVencidas(LocalDateTime.now());
    }

    /**
     * Actualizar tarea
     */
    public Tarea actualizarTarea(Long id, String titulo, String descripcion) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + id));

        tarea.setTitulo(titulo);
        tarea.setDescripcion(descripcion);

        Tarea tareaActualizada = tareaRepository.save(tarea);
        log.info("Tarea actualizada: {}", tareaActualizada.getTitulo());

        return tareaActualizada;
    }

    /**
     * Eliminar tarea
     */
    public void eliminarTarea(Long id) {
        Tarea tarea = tareaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + id));

        tareaRepository.delete(tarea);
        log.info("Tarea eliminada: {}", tarea.getTitulo());
    }

    /**
     * Método programado para verificar tareas próximas a vencer
     * Se ejecuta cada hora
     */
    @Scheduled(fixedRate = 3600000) // 1 hora en milisegundos
    public void verificarTareasProximasAVencer() {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime limite = ahora.plusHours(24);

        List<Tarea> tareasProximas = tareaRepository.findTareasProximasAVencer(ahora, limite);

        for (Tarea tarea : tareasProximas) {
            tarea.agregarObservador(notificacionService);
            // Aplicando Information Expert - Tarea sabe si está próxima a vencer
            if (tarea.estaProximaAVencer()) {
                tarea.notificarProximoVencimiento();
            }
        }

        if (!tareasProximas.isEmpty()) {
            log.info("Verificación de vencimientos: {} tareas próximas a vencer", tareasProximas.size());
        }
    }
}
