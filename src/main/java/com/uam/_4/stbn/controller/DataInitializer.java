//package com.uam._4.stbn.controller;
//
//import com.uam._4.stbn.model.EstadoTarea;
//import com.uam._4.stbn.model.PrioridadTarea;
//import com.uam._4.stbn.model.Tablero;
//import com.uam._4.stbn.model.Tarea;
//import com.uam._4.stbn.model.Usuario;
//import com.uam._4.stbn.service.TableroService;
//import com.uam._4.stbn.service.TareaService;
//import com.uam._4.stbn.service.UsuarioService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDateTime;
//
///**
// * Componente para inicializar datos de prueba en el sistema.
// * Demuestra la aplicación de los patrones Creator e Information Expert.
// */
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class DataInitializer implements CommandLineRunner {
//
//    private final UsuarioService usuarioService;
//    private final TableroService tableroService;
//    private final TareaService tareaService;
//
//    @Override
//    public void run(String... args) throws Exception {
//        log.info("Inicializando datos de prueba del sistema...");
//
//        try {
//            // Crear usuarios de prueba
//            Usuario admin = usuarioService.crearUsuario("admin", "Administrador Sistema", "admin@taskboard.com");
//            Usuario desarrollador = usuarioService.crearUsuario("dev1", "María González", "maria@taskboard.com");
//            Usuario disenador = usuarioService.crearUsuario("design1", "Carlos Ruiz", "carlos@taskboard.com");
//            Usuario tester = usuarioService.crearUsuario("qa1", "Ana López", "ana@taskboard.com");
//
//            log.info("✅ Usuarios creados exitosamente");
//
//            // Crear tableros de prueba
//            Tablero tableroDesarrollo = tableroService.crearTablero(
//                "Desarrollo Web",
//                "Tablero para gestionar el desarrollo de la aplicación web",
//                admin.getId()
//            );
//
//            Tablero tableroDiseno = tableroService.crearTablero(
//                "Diseño UX/UI",
//                "Tablero para gestionar las tareas de diseño de interfaz",
//                disenador.getId()
//            );
//
//            log.info("✅ Tableros creados exitosamente");
//
//            // Crear tareas de desarrollo con diferentes estados y prioridades
//            crearTareasDesarrollo(tableroDesarrollo, desarrollador, tester);
//            crearTareasDiseno(tableroDiseno, disenador);
//
//            log.info("✅ Tareas creadas exitosamente");
//            log.info("🚀 Sistema inicializado con datos de prueba");
//            log.info("📊 Accede a http://localhost:8080 para ver la aplicación");
//            log.info("🗄️ Consola H2: http://localhost:8080/h2-console");
//
//        } catch (Exception e) {
//            log.error("❌ Error al inicializar datos de prueba: {}", e.getMessage());
//        }
//    }
//
//    private void crearTareasDesarrollo(Tablero tablero, Usuario desarrollador, Usuario tester) {
//        // Tareas en estado NUEVA
//        Tarea tarea1 = tableroService.crearTarea(
//            tablero.getId(),
//            "Implementar autenticación JWT",
//            "Desarrollar sistema de autenticación con tokens JWT para mayor seguridad",
//            PrioridadTarea.ALTA,
//            desarrollador.getId()
//        );
//        tareaService.establecerFechaLimite(tarea1.getId(), LocalDateTime.now().plusDays(7));
//
//        Tarea tarea2 = tableroService.crearTarea(
//            tablero.getId(),
//            "Optimizar consultas de base de datos",
//            "Revisar y optimizar las consultas SQL para mejorar el rendimiento",
//            PrioridadTarea.MEDIA,
//            desarrollador.getId()
//        );
//        tareaService.establecerFechaLimite(tarea2.getId(), LocalDateTime.now().plusDays(10));
//
//        // Tareas EN_PROGRESO
//        Tarea tarea3 = tableroService.crearTarea(
//            tablero.getId(),
//            "Desarrollar API REST",
//            "Crear endpoints RESTful para la gestión de tareas",
//            PrioridadTarea.URGENTE,
//            desarrollador.getId()
//        );
//        tareaService.establecerFechaLimite(tarea3.getId(), LocalDateTime.now().plusDays(3));
//        tareaService.cambiarEstadoTarea(tarea3.getId(), EstadoTarea.EN_PROGRESO);
//
//        // Tareas BLOQUEADA
//        Tarea tarea4 = tableroService.crearTarea(
//            tablero.getId(),
//            "Integrar sistema de pagos",
//            "Pendiente de aprobación de términos y condiciones",
//            PrioridadTarea.ALTA,
//            desarrollador.getId()
//        );
//        tareaService.establecerFechaLimite(tarea4.getId(), LocalDateTime.now().plusDays(14));
//        tareaService.cambiarEstadoTarea(tarea4.getId(), EstadoTarea.EN_PROGRESO);
//        tareaService.cambiarEstadoTarea(tarea4.getId(), EstadoTarea.BLOQUEADA);
//
//        // Tareas COMPLETADA
//        Tarea tarea5 = tableroService.crearTarea(
//            tablero.getId(),
//            "Configurar base de datos",
//            "Configuración inicial de la base de datos H2",
//            PrioridadTarea.ALTA,
//            desarrollador.getId()
//        );
//        tareaService.cambiarEstadoTarea(tarea5.getId(), EstadoTarea.EN_PROGRESO);
//        tareaService.cambiarEstadoTarea(tarea5.getId(), EstadoTarea.COMPLETADA);
//
//        // Tarea de testing
//        Tarea tareaTest = tableroService.crearTarea(
//            tablero.getId(),
//            "Pruebas de integración",
//            "Ejecutar pruebas de integración del módulo de usuarios",
//            PrioridadTarea.MEDIA,
//            tester.getId()
//        );
//        tareaService.establecerFechaLimite(tareaTest.getId(), LocalDateTime.now().plusDays(5));
//    }
//
//    private void crearTareasDiseno(Tablero tablero, Usuario disenador) {
//        // Tareas de diseño
//        Tarea tarea1 = tableroService.crearTarea(
//            tablero.getId(),
//            "Diseñar wireframes",
//            "Crear wireframes para las pantallas principales de la aplicación",
//            PrioridadTarea.ALTA,
//            disenador.getId()
//        );
//        tareaService.establecerFechaLimite(tarea1.getId(), LocalDateTime.now().plusDays(4));
//        tareaService.cambiarEstadoTarea(tarea1.getId(), EstadoTarea.COMPLETADA);
//
//        Tarea tarea2 = tableroService.crearTarea(
//            tablero.getId(),
//            "Definir paleta de colores",
//            "Establecer la paleta de colores principal y secundaria de la aplicación",
//            PrioridadTarea.MEDIA,
//            disenador.getId()
//        );
//        tareaService.cambiarEstadoTarea(tarea2.getId(), EstadoTarea.EN_PROGRESO);
//
//        Tarea tarea3 = tableroService.crearTarea(
//            tablero.getId(),
//            "Crear mockups de alta fidelidad",
//            "Desarrollar mockups detallados para la interfaz de usuario",
//            PrioridadTarea.URGENTE,
//            disenador.getId()
//        );
//        tareaService.establecerFechaLimite(tarea3.getId(), LocalDateTime.now().plusDays(2));
//
//        // Tarea próxima a vencer para demostrar notificaciones
//        Tarea tareaVencimiento = tableroService.crearTarea(
//            tablero.getId(),
//            "Revisar accesibilidad",
//            "Verificar que el diseño cumple con estándares de accesibilidad",
//            PrioridadTarea.ALTA,
//            disenador.getId()
//        );
//        // Fecha límite en pocas horas para activar notificación
//        tareaService.establecerFechaLimite(tareaVencimiento.getId(), LocalDateTime.now().plusHours(6));
//    }
//}
