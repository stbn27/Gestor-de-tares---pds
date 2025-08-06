package com.uam._4.stbn.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Tarea que representa una tarea individual.
 * Aplicando patrón Information Expert - Tarea conoce su estado, vencimiento, etc.
 * Aplicando patrón State - El estado de la tarea determina su comportamiento.
 */
@Entity
@Table(name = "tareas")
@Data
@EqualsAndHashCode(exclude = {"tablero", "usuarioAsignado", "observadores"})
@ToString(exclude = {"tablero", "usuarioAsignado", "observadores"})
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoTarea estado = EstadoTarea.NUEVA;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioridadTarea prioridad = PrioridadTarea.MEDIA;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_limite")
    private LocalDateTime fechaLimite;

    @Column(name = "fecha_completada")
    private LocalDateTime fechaCompletada;

    // Relación con el tablero
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tablero_id", nullable = false)
    private Tablero tablero;

    // Relación con el usuario asignado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_asignado_id")
    private Usuario usuarioAsignado;

    // Lista de observadores para el patrón Observer
    @Transient
    private List<TareaObserver> observadores = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }

    /**
     * Information Expert - Tarea sabe si está vencida
     */
    public boolean estaVencida() {
        if (fechaLimite == null || estado == EstadoTarea.COMPLETADA) {
            return false;
        }
        return LocalDateTime.now().isAfter(fechaLimite);
    }

    /**
     * Information Expert - Tarea sabe si está próxima a vencer (menos de 24 horas)
     */
    public boolean estaProximaAVencer() {
        if (fechaLimite == null || estado == EstadoTarea.COMPLETADA) {
            return false;
        }
        LocalDateTime ahora = LocalDateTime.now();
        return ahora.isBefore(fechaLimite) && ahora.plusHours(24).isAfter(fechaLimite);
    }

    /**
     * Patrón State - Cambio de estado con validación
     */
    public boolean cambiarEstado(EstadoTarea nuevoEstado) {
        if (!this.estado.puedeTransicionarA(nuevoEstado)) {
            return false;
        }

        EstadoTarea estadoAnterior = this.estado;
        this.estado = nuevoEstado;

        // Si se completa la tarea, registrar fecha
        if (nuevoEstado == EstadoTarea.COMPLETADA) {
            this.fechaCompletada = LocalDateTime.now();
        }

        // Notificar a observadores
        notificarCambioEstado(estadoAnterior, nuevoEstado);
        return true;
    }

    /**
     * Information Expert - Tarea sabe cuánto tiempo lleva activa
     */
    public long getDiasActiva() {
        LocalDateTime fechaReferencia = fechaCompletada != null ? fechaCompletada : LocalDateTime.now();
        return java.time.Duration.between(fechaCreacion, fechaReferencia).toDays();
    }

    // Métodos para el patrón Observer
    public void agregarObservador(TareaObserver observer) {
        if (!observadores.contains(observer)) {
            observadores.add(observer);
        }
    }

    public void removerObservador(TareaObserver observer) {
        observadores.remove(observer);
    }

    private void notificarCambioEstado(EstadoTarea estadoAnterior, EstadoTarea estadoNuevo) {
        for (TareaObserver observer : observadores) {
            observer.onCambioEstado(this, estadoAnterior, estadoNuevo);
        }
    }

    public void notificarProximoVencimiento() {
        for (TareaObserver observer : observadores) {
            observer.onProximoVencimiento(this);
        }
    }

    /**
     * Information Expert - Tarea puede asignarse a un usuario
     */
    public void asignarA(Usuario usuario) {
        this.usuarioAsignado = usuario;
        if (usuario != null && !usuario.getTareasAsignadas().contains(this)) {
            usuario.getTareasAsignadas().add(this);
        }
    }
}
