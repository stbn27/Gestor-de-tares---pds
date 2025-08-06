package com.uam._4.stbn.controller;

import com.uam._4.stbn.model.EstadoTarea;
import com.uam._4.stbn.model.PrioridadTarea;
import com.uam._4.stbn.model.Tablero;
import com.uam._4.stbn.model.Tarea;
import com.uam._4.stbn.model.Usuario;
import com.uam._4.stbn.service.TableroService;
import com.uam._4.stbn.service.TareaService;
import com.uam._4.stbn.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Controlador principal de la aplicación.
 * Aplicando patrón Controller (GRASP) - Recibe solicitudes HTTP y delega a servicios.
 */
@Controller
@RequiredArgsConstructor
public class TableroController {

    private final TableroService tableroService;
    private final UsuarioService usuarioService;
    private final TareaService tareaService;

    /**
     * Página principal - mostrar todos los tableros
     */
    @GetMapping("/")
    public String index(Model model) {
        List<Tablero> tableros = tableroService.obtenerTablerosActivos();
        List<Usuario> usuarios = usuarioService.obtenerUsuariosActivos();

        model.addAttribute("tableros", tableros);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("nuevoTablero", new Tablero());
        model.addAttribute("nuevoUsuario", new Usuario());

        return "index";
    }

    /**
     * Mostrar detalle de un tablero con sus tareas agrupadas por estado
     */
    @GetMapping("/tablero/{id}")
    public String verTablero(@PathVariable Long id, Model model) {
        Optional<Tablero> tableroOpt = tableroService.buscarPorId(id);

        if (tableroOpt.isEmpty()) {
            return "redirect:/?error=Tablero no encontrado";
        }

        Tablero tablero = tableroOpt.get();

        Map<EstadoTarea, List<Tarea>> tareasAgrupadasPorEstado =
            tableroService.obtenerTareasAgrupadasPorEstado(id);

        TableroService.EstadisticasTablero estadisticas =
            tableroService.obtenerEstadisticas(id);

        List<Usuario> usuarios = usuarioService.obtenerUsuariosActivos();

        // Crear listas separadas para cada estado para simplificar el acceso en Thymeleaf
        List<Tarea> tareasNuevas = tareasAgrupadasPorEstado.getOrDefault(EstadoTarea.NUEVA, List.of());
        List<Tarea> tareasEnProgreso = tareasAgrupadasPorEstado.getOrDefault(EstadoTarea.EN_PROGRESO, List.of());
        List<Tarea> tareasBloqueadas = tareasAgrupadasPorEstado.getOrDefault(EstadoTarea.BLOQUEADA, List.of());
        List<Tarea> tareasCompletadas = tareasAgrupadasPorEstado.getOrDefault(EstadoTarea.COMPLETADA, List.of());

        model.addAttribute("tablero", tablero);
        model.addAttribute("tareasAgrupadasPorEstado", tareasAgrupadasPorEstado);
        model.addAttribute("tareasNuevas", tareasNuevas);
        model.addAttribute("tareasEnProgreso", tareasEnProgreso);
        model.addAttribute("tareasBloqueadas", tareasBloqueadas);
        model.addAttribute("tareasCompletadas", tareasCompletadas);
        model.addAttribute("estadisticas", estadisticas);
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("estados", EstadoTarea.values());
        model.addAttribute("prioridades", PrioridadTarea.values());
        model.addAttribute("nuevaTarea", new Tarea());

        return "tablero-detalle";
    }

    /**
     * Crear nuevo tablero
     */
    @PostMapping("/tablero/crear")
    public String crearTablero(@RequestParam String nombre,
                              @RequestParam String descripcion,
                              @RequestParam Long creadorId,
                              RedirectAttributes redirectAttributes) {
        try {
            Tablero tablero = tableroService.crearTablero(nombre, descripcion, creadorId);
            redirectAttributes.addFlashAttribute("mensaje",
                "Tablero '" + tablero.getNombre() + "' creado exitosamente");
            return "redirect:/tablero/" + tablero.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    /**
     * Crear nueva tarea en un tablero
     */
    @PostMapping("/tablero/{tableroId}/tarea/crear")
    public String crearTarea(@PathVariable Long tableroId,
                           @RequestParam String titulo,
                           @RequestParam String descripcion,
                           @RequestParam PrioridadTarea prioridad,
                           @RequestParam(required = false) Long usuarioAsignadoId,
                           @RequestParam(required = false)
                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
                           LocalDateTime fechaLimite,
                           RedirectAttributes redirectAttributes) {
        try {
            Tarea tarea = tableroService.crearTarea(tableroId, titulo, descripcion,
                                                   prioridad, usuarioAsignadoId);

            if (fechaLimite != null) {
                tareaService.establecerFechaLimite(tarea.getId(), fechaLimite);
            }

            redirectAttributes.addFlashAttribute("mensaje",
                "Tarea '" + tarea.getTitulo() + "' creada exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/tablero/" + tableroId;
    }

    /**
     * Cambiar estado de una tarea
     */
    @PostMapping("/tarea/{tareaId}/cambiar-estado")
    public String cambiarEstadoTarea(@PathVariable Long tareaId,
                                   @RequestParam EstadoTarea nuevoEstado,
                                   RedirectAttributes redirectAttributes) {
        try {
            Optional<Tarea> tareaOpt = tareaService.buscarPorId(tareaId);
            if (tareaOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Tarea no encontrada");
                return "redirect:/";
            }

            boolean cambioExitoso = tareaService.cambiarEstadoTarea(tareaId, nuevoEstado);

            if (cambioExitoso) {
                redirectAttributes.addFlashAttribute("mensaje",
                    "Estado cambiado a: " + nuevoEstado.getDisplayName());
            } else {
                redirectAttributes.addFlashAttribute("error",
                    "No se puede cambiar al estado: " + nuevoEstado.getDisplayName());
            }

            return "redirect:/tablero/" + tareaOpt.get().getTablero().getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    /**
     * Asignar tarea a usuario
     */
    @PostMapping("/tarea/{tareaId}/asignar")
    public String asignarTarea(@PathVariable Long tareaId,
                             @RequestParam Long usuarioId,
                             RedirectAttributes redirectAttributes) {
        try {
            Optional<Tarea> tareaOpt = tareaService.buscarPorId(tareaId);
            if (tareaOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Tarea no encontrada");
                return "redirect:/";
            }

            tareaService.asignarTarea(tareaId, usuarioId);
            redirectAttributes.addFlashAttribute("mensaje", "Tarea asignada exitosamente");

            return "redirect:/tablero/" + tareaOpt.get().getTablero().getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/";
        }
    }

    /**
     * Crear nuevo usuario
     */
    @PostMapping("/usuario/crear")
    public String crearUsuario(@RequestParam String nombreUsuario,
                             @RequestParam String nombre,
                             @RequestParam String email,
                             RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioService.crearUsuario(nombreUsuario, nombre, email);
            redirectAttributes.addFlashAttribute("mensaje",
                "Usuario '" + usuario.getNombreUsuario() + "' creado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/";
    }


}
