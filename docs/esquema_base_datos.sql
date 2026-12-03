-- Esquema SQLite v3: Aplicación Móvil de Apoyo Emocional para Estudiantes
-- Base de datos: apoyo_emocional_estudiantil.db (Versión 3)
-- Sin PIN/huella; todas las tablas de seguimiento inician vacías para cada usuario.

PRAGMA foreign_keys = ON;

CREATE TABLE usuarios (
    id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    nombre_usuario TEXT NOT NULL UNIQUE,
    correo TEXT NOT NULL UNIQUE,
    fecha_nacimiento TEXT,
    telefono TEXT DEFAULT '',
    direccion TEXT DEFAULT '',
    institucion TEXT DEFAULT '',
    contrasena TEXT NOT NULL,
    sesion_activa INTEGER DEFAULT 0,
    notificaciones_activas INTEGER DEFAULT 1,
    permiso_notif_preguntado INTEGER DEFAULT 0,
    fecha_registro TEXT NOT NULL
);

CREATE TABLE registros_emocionales (
    id_registro INTEGER PRIMARY KEY AUTOINCREMENT,
    id_usuario INTEGER NOT NULL,
    estado_emocional TEXT NOT NULL, -- Alegría, Tristeza, Enojo, Aburrimiento, Ansiedad
    intensidad INTEGER NOT NULL DEFAULT 3,
    nota_emocion TEXT,
    carga_academica TEXT,
    reflexion TEXT,
    origen TEXT NOT NULL DEFAULT 'Emotional Quiz Fast',
    fecha_hora TEXT NOT NULL,
    id_remoto TEXT UNIQUE,
    sincronizado INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE evaluaciones_checking (
    id_evaluacion INTEGER PRIMARY KEY AUTOINCREMENT,
    id_usuario INTEGER NOT NULL,
    emocion TEXT NOT NULL,
    resumen_resultado TEXT NOT NULL,
    respuestas_multiples_json TEXT NOT NULL,
    respuestas_abiertas_json TEXT NOT NULL,
    fecha_hora TEXT NOT NULL,
    id_remoto TEXT UNIQUE,
    sincronizado INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE actividades_realizadas (
    id_actividad INTEGER PRIMARY KEY AUTOINCREMENT,
    id_usuario INTEGER NOT NULL,
    tipo TEXT NOT NULL, -- Respiración o Ejercicio
    nombre TEXT NOT NULL,
    duracion_segundos INTEGER NOT NULL DEFAULT 60,
    fecha_hora TEXT NOT NULL,
    id_remoto TEXT UNIQUE,
    sincronizado INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE eventos_calendario (
    id_evento INTEGER PRIMARY KEY AUTOINCREMENT,
    id_usuario INTEGER NOT NULL,
    fecha_inicio TEXT NOT NULL, -- yyyy-MM-dd (fecha calendario pura)
    fecha_fin TEXT NOT NULL,    -- yyyy-MM-dd (fecha calendario pura)
    descripcion TEXT NOT NULL,
    color_hex TEXT NOT NULL,
    id_remoto TEXT UNIQUE,
    sincronizado INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE notificaciones (
    id_notificacion INTEGER PRIMARY KEY AUTOINCREMENT,
    id_usuario INTEGER NOT NULL,
    titulo TEXT NOT NULL,
    mensaje TEXT NOT NULL,
    tipo TEXT NOT NULL,
    fecha_hora TEXT NOT NULL,
    leida INTEGER NOT NULL DEFAULT 0,
    id_remoto TEXT UNIQUE,
    sincronizado INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE TABLE consejos_diarios (
    id_consejo INTEGER PRIMARY KEY AUTOINCREMENT,
    id_remoto TEXT UNIQUE,
    titulo TEXT NOT NULL,
    contenido TEXT NOT NULL,
    categoria TEXT,
    fecha_actualizacion TEXT NOT NULL
);

CREATE TABLE contactos_confianza (
    id_contacto INTEGER PRIMARY KEY AUTOINCREMENT,
    id_usuario INTEGER NOT NULL,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL,
    relacion TEXT,
    id_remoto TEXT UNIQUE,
    sincronizado INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

CREATE INDEX idx_registros_usuario_fecha ON registros_emocionales(id_usuario, fecha_hora DESC);
CREATE INDEX idx_checking_usuario_fecha ON evaluaciones_checking(id_usuario, fecha_hora DESC);
CREATE INDEX idx_actividades_usuario ON actividades_realizadas(id_usuario, fecha_hora DESC);
CREATE INDEX idx_eventos_usuario ON eventos_calendario(id_usuario, fecha_inicio ASC);
CREATE INDEX idx_notif_usuario_leida ON notificaciones(id_usuario, leida, id_notificacion DESC);
CREATE INDEX idx_contactos_usuario ON contactos_confianza(id_usuario);
