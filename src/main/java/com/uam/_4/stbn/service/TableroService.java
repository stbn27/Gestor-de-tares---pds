package com.uam._4.stbn.service;

import com.uam._4.stbn.model.EstadoTarea;
import com.uam._4.stbn.model.PrioridadTarea;
import com.uam._4.stbn.model.Tablero;
import com.uam._4.stbn.model.Tarea;
import com.uam._4.stbn.model.Usuario;
import com.uam._4.stbn.repository.TableroRepository;
import com.uam._4.stbn.repository.TareaRepository;
import com.uam._4.stbn.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servicio para gestionar tableros.
 * Aplicando patrón Controller (GRASP) - Coordina las operaciones de Tablero.
 * Aplicando patrón Creator - Facilita la creación de tableros y sus tareas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TableroService {

    private final TableroRepository tableroRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacionService notificacionService;
    private final TareaRepository tareaRepository;

    /**
     * Crear un nuevo tablero
     * Aplicando patrón Creator - el servicio coordina la creación
     */
    public Tablero crearTablero(String nombre, String descripcion, Long creadorId) {
        Usuario creador = usuarioRepository.findById(creadorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + creadorId));

        // Aplicando patrón Creator - Usuario crea el tablero
        Tablero tablero = creador.crearTablero(nombre, descripcion);
        Tablero tableroGuardado = tableroRepository.save(tablero);

        log.info("Tablero creado: {} por usuario: {}", tableroGuardado.getNombre(), creador.getNombreUsuario());
        notificacionService.enviarNotificacionPersonalizada(
            "Tablero Creado",
            String.format("Se creó el tablero '%s'", tableroGuardado.getNombre())
        );

        return tableroGuardado;
    }

    /**
     * Buscar tablero por ID
     */
    @Transactional(readOnly = true)
    public Optional<Tablero> buscarPorId(Long id) {
        return tableroRepository.findById(id);
    }

    /**
     * Obtener todos los tableros activos
     */
    @Transactional(readOnly = true)
    public List<Tablero> obtenerTablerosActivos() {
        return tableroRepository.findTablerosActivosOrdenadosPorFecha();
    }

    /**
     * Obtener tableros de un usuario específico
     */
    @Transactional(readOnly = true)
    public List<Tablero> obtenerTablerosPorUsuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioId));

        return tableroRepository.findByCreadorAndActivoTrue(usuario);
    }

    /**
     * Crear tarea en un tablero
     * Aplicando patrón Creator - Tablero crea la tarea
     */
    public Tarea crearTarea(Long tableroId, String titulo, String descripcion,
                           PrioridadTarea prioridad, Long usuarioAsignadoId) {
        Tablero tablero = tableroRepository.findById(tableroId)
                .orElseThrow(() -> new IllegalArgumentException("Tablero no encontrado: " + tableroId));

        // Crear la tarea directamente sin usar el método del tablero
        Tarea tarea = new Tarea();
        tarea.setTitulo(titulo);
        tarea.setDescripcion(descripcion);
        tarea.setPrioridad(prioridad);
        tarea.setTablero(tablero);
        tarea.setEstado(EstadoTarea.NUEVA);

        // Asignar usuario si se especifica
        if (usuarioAsignadoId != null) {
            Usuario usuarioAsignado = usuarioRepository.findById(usuarioAsignadoId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuarioAsignadoId));
            tarea.setUsuarioAsignado(usuarioAsignado);
        }

        // Registrar el servicio de notificaciones como observador
        tarea.agregarObservador(notificacionService);

        // Guardar la tarea directamente usando su repositorio
        Tarea tareaGuardada = tareaRepository.save(tarea);
        log.info("Tarea creada: {} en tablero: {}", tareaGuardada.getTitulo(), tablero.getNombre());

        return tareaGuardada;
    }

    /**
     * Obtener tareas agrupadas por estado
     * Aplicando Information Expert - Tablero conoce sus tareas
     */
    @Transactional(readOnly = true)
    public Map<EstadoTarea, List<Tarea>> obtenerTareasAgrupadasPorEstado(Long tableroId) {
        log.debug("=== OBTENIENDO TAREAS PARA TABLERO ID: {} ===", tableroId);

        // Intentar con la consulta JPQL explícita primero
        List<Tarea> todasLasTareas = tareaRepository.findTareasByTableroId(tableroId);

        log.debug("Tareas encontradas en BD: {}", todasLasTareas.size());

        // Listar todas las tareas encontradas
        if (todasLasTareas.isEmpty()) {
            log.warn("⚠️ NO SE ENCONTRARON TAREAS para tablero ID: {}", tableroId);

            // Verificar si hay tareas en general en la BD
            List<Tarea> todasLasTareasEnBD = tareaRepository.findAll();
            log.debug("Total de tareas en la BD: {}", todasLasTareasEnBD.size());

            for (Tarea tarea : todasLasTareasEnBD) {
                log.debug("  - Tarea global: {} (ID: {}, Tablero ID: {}, Estado: {})",
                         tarea.getTitulo(), tarea.getId(),
                         tarea.getTablero() != null ? tarea.getTablero().getId() : "NULL",
                         tarea.getEstado());
            }
        } else {
            for (Tarea tarea : todasLasTareas) {
                log.debug("  - Tarea encontrada: {} (ID: {}, Estado: {})",
                         tarea.getTitulo(), tarea.getId(), tarea.getEstado());
            }
        }

        Map<EstadoTarea, List<Tarea>> resultado = todasLasTareas.stream()
                .collect(Collectors.groupingBy(Tarea::getEstado));

        log.debug("Mapa agrupado por estado:");
        for (Map.Entry<EstadoTarea, List<Tarea>> entry : resultado.entrySet()) {
            log.debug("  - Estado {}: {} tareas", entry.getKey(), entry.getValue().size());
        }

        // Asegurarse de que todos los estados estén presentes en el mapa (aunque sea vacío)
        for (EstadoTarea estado : EstadoTarea.values()) {
            resultado.putIfAbsent(estado, List.of());
        }

        log.debug("Mapa final con todos los estados:");
        for (Map.Entry<EstadoTarea, List<Tarea>> entry : resultado.entrySet()) {
            log.debug("  - Estado {}: {} tareas", entry.getKey(), entry.getValue().size());
        }

        return resultado;
    }

    /**
     * Obtener estadísticas del tablero
     * Aplicando Information Expert - Tablero conoce sus estadísticas
     */
    @Transactional(readOnly = true)
    public EstadisticasTablero obtenerEstadisticas(Long tableroId) {
        Tablero tablero = tableroRepository.findById(tableroId)
                .orElseThrow(() -> new IllegalArgumentException("Tablero no encontrado: " + tableroId));

        // Usar la misma consulta que para obtener tareas agrupadas
        List<Tarea> todasLasTareas = tareaRepository.findTareasByTableroId(tableroId);

        log.debug("Estadísticas - Tareas encontradas: {}", todasLasTareas.size());

        int totalTareas = todasLasTareas.size();
        int tareasCompletadas = (int) todasLasTareas.stream()
                .filter(tarea -> tarea.getEstado() == EstadoTarea.COMPLETADA)
                .count();

        double porcentajeCompletado = totalTareas > 0 ? (double) tareasCompletadas / totalTareas * 100 : 0.0;

        boolean tieneTareasVencidas = todasLasTareas.stream()
                .anyMatch(Tarea::estaVencida);

        Map<EstadoTarea, Integer> tareasPorEstado = todasLasTareas.stream()
                .collect(Collectors.groupingBy(
                    Tarea::getEstado,
                    Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
                ));

        return new EstadisticasTablero(
            totalTareas,
            tareasCompletadas,
            porcentajeCompletado,
            tieneTareasVencidas,
            tareasPorEstado
        );
    }

    /**
     * Actualizar tablero
     */
    public Tablero actualizarTablero(Long id, String nombre, String descripcion) {
        Tablero tablero = tableroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tablero no encontrado: " + id));

        tablero.setNombre(nombre);
        tablero.setDescripcion(descripcion);

        Tablero tableroActualizado = tableroRepository.save(tablero);
        log.info("Tablero actualizado: {}", tableroActualizado.getNombre());

        return tableroActualizado;
    }

    /**
     * Desactivar tablero (eliminación lógica)
     */
    public void desactivarTablero(Long id) {
        Tablero tablero = tableroRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tablero no encontrado: " + id));

        tablero.setActivo(false);
        tableroRepository.save(tablero);
        log.info("Tablero desactivado: {}", tablero.getNombre());
    }

    /**
     * Clase interna para estadísticas del tablero
     */
    public record EstadisticasTablero(
            int totalTareas,
            int tareasCompletadas,
            double porcentajeCompletado,
            boolean tieneTareasVencidas,
            Map<EstadoTarea, Integer> tareasPorEstado
    ) {}
}
