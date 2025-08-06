package com.uam._4.stbn.repository;

import com.uam._4.stbn.model.EstadoTarea;
import com.uam._4.stbn.model.PrioridadTarea;
import com.uam._4.stbn.model.Tablero;
import com.uam._4.stbn.model.Tarea;
import com.uam._4.stbn.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositorio para la entidad Tarea
 */
@Repository
public interface TareaRepository extends JpaRepository<Tarea, Long> {

    List<Tarea> findByTablero(Tablero tablero);

    List<Tarea> findByTablero_Id(Long tableroId);

    @Query("SELECT t FROM Tarea t WHERE t.tablero.id = :tableroId")
    List<Tarea> findTareasByTableroId(@Param("tableroId") Long tableroId);

    List<Tarea> findByTableroAndEstado(Tablero tablero, EstadoTarea estado);

    List<Tarea> findByUsuarioAsignado(Usuario usuario);

    List<Tarea> findByUsuarioAsignadoAndEstado(Usuario usuario, EstadoTarea estado);

    List<Tarea> findByEstado(EstadoTarea estado);

    List<Tarea> findByPrioridad(PrioridadTarea prioridad);

    @Query("SELECT t FROM Tarea t WHERE t.fechaLimite < :fecha AND t.estado != 'COMPLETADA'")
    List<Tarea> findTareasVencidas(@Param("fecha") LocalDateTime fecha);

    @Query("SELECT t FROM Tarea t WHERE t.fechaLimite BETWEEN :inicio AND :fin AND t.estado != 'COMPLETADA'")
    List<Tarea> findTareasProximasAVencer(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT t FROM Tarea t WHERE t.tablero = :tablero ORDER BY t.prioridad DESC, t.fechaCreacion ASC")
    List<Tarea> findTareasPorTableroOrdenadas(@Param("tablero") Tablero tablero);
}
