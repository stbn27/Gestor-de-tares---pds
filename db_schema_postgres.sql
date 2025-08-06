-- Schema SQL para PostgreSQL - TaskBoard Colaborativo
-- Creación de tablas para las entidades: Usuario, Tablero, Tarea

-- Tabla usuarios
CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre_usuario VARCHAR(255) NOT NULL UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN NOT NULL DEFAULT true
);

-- Tabla tableros
CREATE TABLE tableros (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    descripcion VARCHAR(500),
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN NOT NULL DEFAULT true,
    creador_id BIGINT,
    CONSTRAINT fk_tablero_creador FOREIGN KEY (creador_id) REFERENCES usuarios(id)
);

-- Tabla tareas
CREATE TABLE tareas (
    id BIGSERIAL PRIMARY KEY,
    titulo VARCHAR(255) NOT NULL,
    descripcion VARCHAR(1000),
    estado VARCHAR(20) NOT NULL DEFAULT 'NUEVA',
    prioridad VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_limite TIMESTAMP,
    fecha_completada TIMESTAMP,
    tablero_id BIGINT NOT NULL,
    usuario_asignado_id BIGINT,
    CONSTRAINT fk_tarea_tablero FOREIGN KEY (tablero_id) REFERENCES tableros(id) ON DELETE CASCADE,
    CONSTRAINT fk_tarea_usuario_asignado FOREIGN KEY (usuario_asignado_id) REFERENCES usuarios(id),
    CONSTRAINT chk_estado CHECK (estado IN ('NUEVA', 'EN_PROGRESO', 'BLOQUEADA', 'COMPLETADA')),
    CONSTRAINT chk_prioridad CHECK (prioridad IN ('BAJA', 'MEDIA', 'ALTA', 'URGENTE'))
);

-- Índices para mejorar el rendimiento
CREATE INDEX idx_usuarios_nombre_usuario ON usuarios(nombre_usuario);
CREATE INDEX idx_usuarios_email ON usuarios(email);
CREATE INDEX idx_tableros_creador ON tableros(creador_id);
CREATE INDEX idx_tableros_activo ON tableros(activo);
CREATE INDEX idx_tareas_tablero ON tareas(tablero_id);
CREATE INDEX idx_tareas_usuario_asignado ON tareas(usuario_asignado_id);
CREATE INDEX idx_tareas_estado ON tareas(estado);
CREATE INDEX idx_tareas_prioridad ON tareas(prioridad);
CREATE INDEX idx_tareas_fecha_limite ON tareas(fecha_limite);

-- Datos de prueba (opcional)
INSERT INTO usuarios (nombre_usuario, nombre, email) VALUES
('admin', 'Administrador', 'admin@taskboard.com'),
('jperez', 'Juan Pérez', 'juan.perez@email.com'),
('mgarcia', 'María García', 'maria.garcia@email.com'),
('cruiz', 'Carlos Ruiz', 'carlos.ruiz@email.com');

INSERT INTO tableros (nombre, descripcion, creador_id) VALUES
('Desarrollo Web', 'Proyecto de desarrollo de aplicación web', 1),
('Diseño UX/UI', 'Diseño de interfaz y experiencia de usuario', 4),
('Marketing Digital', 'Estrategias de marketing online', 2);

INSERT INTO tareas (titulo, descripcion, estado, prioridad, tablero_id, usuario_asignado_id, fecha_limite) VALUES
('Configurar base de datos', 'Configurar PostgreSQL y crear esquemas', 'COMPLETADA', 'ALTA', 1, 1, '2025-08-10 10:00:00'),
('Implementar autenticación', 'Sistema de login y registro de usuarios', 'EN_PROGRESO', 'ALTA', 1, 2, '2025-08-15 17:00:00'),
('Diseñar interfaz principal', 'Crear mockups de la página principal', 'NUEVA', 'MEDIA', 1, 3, '2025-08-20 12:00:00'),
('Pruebas de integración', 'Realizar pruebas del sistema completo', 'NUEVA', 'MEDIA', 1, NULL, '2025-08-25 16:00:00'),
('Documentación API', 'Crear documentación de endpoints', 'BLOQUEADA', 'BAJA', 1, 2, '2025-08-18 14:00:00'),
('Optimizar rendimiento', 'Mejorar velocidad de carga', 'NUEVA', 'MEDIA', 1, NULL, '2025-08-22 11:00:00'),
('Diseñar wireframes', 'Crear estructura básica de pantallas', 'NUEVA', 'ALTA', 2, 4, '2025-08-12 15:00:00'),
('Definir paleta de colores', 'Establecer colores corporativos', 'EN_PROGRESO', 'MEDIA', 2, 3, '2025-08-14 10:00:00'),
('Crear mockups de alta fidelidad', 'Diseños detallados de interfaz', 'NUEVA', 'ALTA', 2, NULL, '2025-08-18 16:00:00'),
('Revisar accesibilidad', 'Verificar cumplimiento de estándares', 'NUEVA', 'MEDIA', 2, 4, '2025-08-20 13:00:00'),
('Estrategia redes sociales', 'Plan de contenido para RRSS', 'EN_PROGRESO', 'ALTA', 3, 2, '2025-08-16 12:00:00'),
('Campaña Google Ads', 'Configurar campañas publicitarias', 'NUEVA', 'MEDIA', 3, NULL, '2025-08-19 09:00:00');
