package com.uam._4.stbn.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Tablero que representa un tablero de tareas.
 * Aplicando patrón Creator - Tablero crea las Tareas ya que las contiene y maneja.
 * Aplicando patrón Information Expert - Tablero conoce sus tareas y estadísticas.
 */
@Entity
@Table(name = "tableros")
@Data
@EqualsAndHashCode(exclude = {"tareas", "creador"})
@ToString(exclude = {"tareas", "creador"})
public class Tablero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "activo")
    private boolean activo = true;

    // Relación con el creador del tablero
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creador_id")
    private Usuario creador;

    // Relación con las tareas del tablero
    @OneToMany(mappedBy = "tablero", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Tarea> tareas = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }

    /**
     * Creator Pattern - Tablero crea Tareas ya que las contiene y maneja
     */
    public Tarea crearTarea(String titulo, String descripcion, PrioridadTarea prioridad) {
        Tarea tarea = new Tarea();
        tarea.setTitulo(titulo);
        tarea.setDescripcion(descripcion);
        tarea.setPrioridad(prioridad);
        tarea.setTablero(this);
        tarea.setEstado(EstadoTarea.NUEVA);
        this.tareas.add(tarea);
        return tarea;
    }

    /**
     * Information Expert - Tablero sabe cuántas tareas tiene por estado
     */
    public List<Tarea> getTareasPorEstado(EstadoTarea estado) {
        return tareas.stream()
                .filter(tarea -> tarea.getEstado() == estado)
                .toList();
    }

    /**
     * Information Expert - Tablero conoce sus estadísticas
     */
    public int getTotalTareas() {
        return tareas.size();
    }

    public int getTareasCompletadas() {
        return (int) tareas.stream()
                .filter(tarea -> tarea.getEstado() == EstadoTarea.COMPLETADA)
                .count();
    }

    public double getPorcentajeCompletado() {
        if (tareas.isEmpty()) return 0.0;
        return (double) getTareasCompletadas() / getTotalTareas() * 100;
    }

    /**
     * Information Expert - Tablero sabe si tiene tareas vencidas
     */
    public boolean tieneTareasVencidas() {
        return tareas.stream().anyMatch(Tarea::estaVencida);
    }
}
