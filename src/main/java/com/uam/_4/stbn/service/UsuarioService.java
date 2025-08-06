package com.uam._4.stbn.service;

import com.uam._4.stbn.model.Usuario;
import com.uam._4.stbn.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio para gestionar usuarios.
 * Aplicando patrón Controller (GRASP) - Coordina las operaciones de Usuario.
 * Aplicando patrón Information Expert - Delega responsabilidades a las entidades apropiadas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Crear un nuevo usuario
     */
    public Usuario crearUsuario(String nombreUsuario, String nombre, String email) {
        // Validar que el nombre de usuario no existe
        if (usuarioRepository.findByNombreUsuario(nombreUsuario).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe: " + nombreUsuario);
        }

        // Validar que el email no existe
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("El email ya está registrado: " + email);
        }

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setActivo(true);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        log.info("Usuario creado: {}", usuarioGuardado.getNombreUsuario());

        return usuarioGuardado;
    }

    /**
     * Buscar usuario por ID
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    /**
     * Buscar usuario por nombre de usuario
     */
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        return usuarioRepository.findByNombreUsuario(nombreUsuario);
    }

    /**
     * Obtener todos los usuarios activos
     */
    @Transactional(readOnly = true)
    public List<Usuario> obtenerUsuariosActivos() {
        return usuarioRepository.findUsuariosActivosOrdenadosPorNombre();
    }

    /**
     * Actualizar información del usuario
     */
    public Usuario actualizarUsuario(Long id, String nombre, String email) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        // Validar email único si cambió
        if (!usuario.getEmail().equals(email)) {
            Optional<Usuario> usuarioConEmail = usuarioRepository.findByEmail(email);
            if (usuarioConEmail.isPresent() && !usuarioConEmail.get().getId().equals(id)) {
                throw new IllegalArgumentException("El email ya está en uso: " + email);
            }
        }

        usuario.setNombre(nombre);
        usuario.setEmail(email);

        Usuario usuarioActualizado = usuarioRepository.save(usuario);
        log.info("Usuario actualizado: {}", usuarioActualizado.getNombreUsuario());

        return usuarioActualizado;
    }

    /**
     * Desactivar usuario (eliminación lógica)
     */
    public void desactivarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        usuario.setActivo(false);
        usuarioRepository.save(usuario);
        log.info("Usuario desactivado: {}", usuario.getNombreUsuario());
    }

    /**
     * Obtener estadísticas del usuario
     */
    @Transactional(readOnly = true)
    public EstadisticasUsuario obtenerEstadisticas(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

        // Aplicando Information Expert - el usuario conoce sus propias estadísticas
        int tareasActivas = usuario.contarTareasActivas();
        boolean tieneTareasVencidas = usuario.tieneTareasVencidas();
        int totalTareas = usuario.getTareasAsignadas().size();
        int tablerosCreados = usuario.getTablerosCreados().size();

        return new EstadisticasUsuario(tareasActivas, totalTareas, tablerosCreados, tieneTareasVencidas);
    }

    /**
     * Clase interna para estadísticas del usuario
     */
    public record EstadisticasUsuario(
            int tareasActivas,
            int totalTareas,
            int tablerosCreados,
            boolean tieneTareasVencidas
    ) {}
}
