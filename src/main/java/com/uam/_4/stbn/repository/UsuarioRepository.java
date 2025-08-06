package com.uam._4.stbn.repository;

import com.uam._4.stbn.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Usuario
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findByActivoTrue();

    @Query("SELECT u FROM Usuario u WHERE u.activo = true ORDER BY u.nombre")
    List<Usuario> findUsuariosActivosOrdenadosPorNombre();

    @Query("SELECT u FROM Usuario u JOIN u.tareasAsignadas t WHERE t.estado != 'COMPLETADA' GROUP BY u ORDER BY COUNT(t) DESC")
    List<Usuario> findUsuariosConMasTareasActivas();
}
