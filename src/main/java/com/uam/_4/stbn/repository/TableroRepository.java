package com.uam._4.stbn.repository;

import com.uam._4.stbn.model.Tablero;
import com.uam._4.stbn.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio para la entidad Tablero
 */
@Repository
public interface TableroRepository extends JpaRepository<Tablero, Long> {

    List<Tablero> findByActivoTrue();

    List<Tablero> findByCreador(Usuario creador);

    List<Tablero> findByCreadorAndActivoTrue(Usuario creador);

    @Query("SELECT t FROM Tablero t WHERE t.activo = true ORDER BY t.fechaCreacion DESC")
    List<Tablero> findTablerosActivosOrdenadosPorFecha();

    @Query("SELECT t FROM Tablero t JOIN t.tareas tar WHERE tar.usuarioAsignado = :usuario AND t.activo = true")
    List<Tablero> findTablerosConTareasAsignadasA(@Param("usuario") Usuario usuario);
}
