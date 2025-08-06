package com.uam._4.stbn.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Usuario que representa a los usuarios del sistema.
 * Aplicando patrón Information Expert - Usuario conoce sus propias tareas asignadas.
 */
@Entity
@Table(name = "usuarios")
@Data
@EqualsAndHashCode(exclude = {"tareasAsignadas", "tablerosCreados"})
@ToString(exclude = {"tareasAsignadas", "tablerosCreados"})
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombreUsuario;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String email;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "activo")
    private boolean activo = true;

    // Relación con tareas asignadas
    @OneToMany(mappedBy = "usuarioAsignado", fetch = FetchType.LAZY)
    private List<Tarea> tareasAsignadas = new ArrayList<>();

    // Relación con tableros creados
    @OneToMany(mappedBy = "creador", fetch = FetchType.LAZY)
    private List<Tablero> tablerosCreados = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }

    /**
     * Information Expert - Usuario sabe cuántas tareas activas tiene
     */
    public int contarTareasActivas() {
        return (int) tareasAsignadas.stream()
                .filter(tarea -> tarea.getEstado().esEstadoActivo())
                .count();
    }

    /**
     * Information Expert - Usuario sabe si tiene tareas vencidas
     */
    public boolean tieneTareasVencidas() {
        return tareasAsignadas.stream()
                .anyMatch(Tarea::estaVencida);
    }

    /**
     * Creator Pattern - Usuario puede crear tableros ya que mantiene la colección
     */
    public Tablero crearTablero(String nombre, String descripcion) {
        Tablero tablero = new Tablero();
        tablero.setNombre(nombre);
        tablero.setDescripcion(descripcion);
        tablero.setCreador(this);
        this.tablerosCreados.add(tablero);
        return tablero;
    }
}
