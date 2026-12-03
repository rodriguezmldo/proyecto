package com.example.proyecto_mobiles.datos.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.proyecto_mobiles.ui.util.FechasCalendarioUtil;




public class BaseDatosEmocionalHelper extends SQLiteOpenHelper {

    public static final String NOMBRE_BD = "apoyo_emocional_estudiantils.db";
    public static final int VERSION_BD = 3;

    public static final String TABLA_USUARIOS = "usuarios";
    public static final String TABLA_REGISTROS = "registros_emocionales";
    public static final String TABLA_CHECKING = "evaluaciones_checking";
    public static final String TABLA_ACTIVIDADES = "actividades_realizadas";
    public static final String TABLA_EVENTOS = "eventos_calendario";
    public static final String TABLA_NOTIFICACIONES = "notificaciones";
    public static final String TABLA_CONSEJOS = "consejos_diarios";
    public static final String TABLA_CONTACTOS = "contactos_confianza";

    private static BaseDatosEmocionalHelper instancia;

    public static synchronized BaseDatosEmocionalHelper obtenerInstancia(Context contexto) {
        if (instancia == null) {
            instancia = new BaseDatosEmocionalHelper(contexto.getApplicationContext());
        }
        return instancia;
    }

    private BaseDatosEmocionalHelper(Context contexto) {
        super(contexto, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Activa llaves foráneas para mantener integridad entre tablas
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLA_USUARIOS + " ("
                + "id_usuario INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "nombre_usuario TEXT NOT NULL UNIQUE, "
                + "correo TEXT NOT NULL UNIQUE, "
                + "fecha_nacimiento TEXT, "
                + "telefono TEXT DEFAULT '', "
                + "direccion TEXT DEFAULT '', "
                + "institucion TEXT DEFAULT '', "
                + "contrasena TEXT NOT NULL, "
                + "sesion_activa INTEGER DEFAULT 0, "
                + "notificaciones_activas INTEGER DEFAULT 1, "
                + "permiso_notif_preguntado INTEGER DEFAULT 0, "
                + "fecha_registro TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLA_REGISTROS + " ("
                + "id_registro INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_usuario INTEGER NOT NULL, "
                + "estado_emocional TEXT NOT NULL, "
                + "intensidad INTEGER NOT NULL DEFAULT 3, "
                + "nota_emocion TEXT, "
                + "carga_academica TEXT, "
                + "reflexion TEXT, "
                + "origen TEXT NOT NULL DEFAULT 'Emotional Quiz Fast', "
                + "fecha_hora TEXT NOT NULL, "
                + "id_remoto TEXT UNIQUE, "
                + "sincronizado INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(id_usuario) REFERENCES " + TABLA_USUARIOS + "(id_usuario) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLA_CHECKING + " ("
                + "id_evaluacion INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_usuario INTEGER NOT NULL, "
                + "emocion TEXT NOT NULL, "
                + "resumen_resultado TEXT NOT NULL, "
                + "respuestas_multiples_json TEXT NOT NULL, "
                + "respuestas_abiertas_json TEXT NOT NULL, "
                + "fecha_hora TEXT NOT NULL, "
                + "id_remoto TEXT UNIQUE, "
                + "sincronizado INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(id_usuario) REFERENCES " + TABLA_USUARIOS + "(id_usuario) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLA_ACTIVIDADES + " ("
                + "id_actividad INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_usuario INTEGER NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "duracion_segundos INTEGER NOT NULL DEFAULT 60, "
                + "fecha_hora TEXT NOT NULL, "
                + "id_remoto TEXT UNIQUE, "
                + "sincronizado INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(id_usuario) REFERENCES " + TABLA_USUARIOS + "(id_usuario) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLA_EVENTOS + " ("
                + "id_evento INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_usuario INTEGER NOT NULL, "
                + "fecha_inicio TEXT NOT NULL, "
                + "fecha_fin TEXT NOT NULL, "
                + "descripcion TEXT NOT NULL, "
                + "color_hex TEXT NOT NULL, "
                + "id_remoto TEXT UNIQUE, "
                + "sincronizado INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(id_usuario) REFERENCES " + TABLA_USUARIOS + "(id_usuario) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLA_NOTIFICACIONES + " ("
                + "id_notificacion INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_usuario INTEGER NOT NULL, "
                + "titulo TEXT NOT NULL, "
                + "mensaje TEXT NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "fecha_hora TEXT NOT NULL, "
                + "leida INTEGER NOT NULL DEFAULT 0, "
                + "id_remoto TEXT UNIQUE, "
                + "sincronizado INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(id_usuario) REFERENCES " + TABLA_USUARIOS + "(id_usuario) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + TABLA_CONSEJOS + " ("
                + "id_consejo INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_remoto TEXT UNIQUE, "
                + "titulo TEXT NOT NULL, "
                + "contenido TEXT NOT NULL, "
                + "categoria TEXT, "
                + "fecha_actualizacion TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLA_CONTACTOS + " ("
                + "id_contacto INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_usuario INTEGER NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "telefono TEXT NOT NULL, "
                + "relacion TEXT, "
                + "id_remoto TEXT UNIQUE, "
                + "sincronizado INTEGER NOT NULL DEFAULT 0, "
                + "FOREIGN KEY(id_usuario) REFERENCES " + TABLA_USUARIOS + "(id_usuario) ON DELETE CASCADE)");

        // Índices para acelerar consultas de historial, calendario y notificaciones
        db.execSQL("CREATE INDEX idx_registros_usuario_fecha ON " + TABLA_REGISTROS + "(id_usuario, fecha_hora DESC)");
        db.execSQL("CREATE INDEX idx_checking_usuario_fecha ON " + TABLA_CHECKING + "(id_usuario, fecha_hora DESC)");
        db.execSQL("CREATE INDEX idx_actividades_usuario ON " + TABLA_ACTIVIDADES + "(id_usuario, fecha_hora DESC)");
        db.execSQL("CREATE INDEX idx_eventos_usuario ON " + TABLA_EVENTOS + "(id_usuario, fecha_inicio ASC)");
        db.execSQL("CREATE INDEX idx_notif_usuario_leida ON " + TABLA_NOTIFICACIONES + "(id_usuario, leida, id_notificacion DESC)");
        db.execSQL("CREATE INDEX idx_contactos_usuario ON " + TABLA_CONTACTOS + "(id_usuario)");

        insertarBaseMinima(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CONTACTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CONSEJOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_NOTIFICACIONES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_EVENTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_ACTIVIDADES);
        db.execSQL("DROP TABLE IF EXISTS sesiones_respiracion");
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_CHECKING);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_REGISTROS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_USUARIOS);
        onCreate(db);
    }

    // Crea únicamente la cuenta demo y consejos base, sin precargar estadísticas falsas
    private void insertarBaseMinima(SQLiteDatabase db) {
        String ahora = FechasCalendarioUtil.fechaHoraActualLocal();
        ContentValues u = new ContentValues();
        u.put("nombre", "Estudiante");
        u.put("nombre_usuario", "estudiante");
        u.put("correo", "estudiante@universidad.edu.mx");
        u.put("fecha_nacimiento", "2004-05-14");
        u.put("telefono", "");
        u.put("direccion", "");
        u.put("institucion", "");
        u.put("contrasena", "12345678");
        u.put("sesion_activa", 0);
        u.put("notificaciones_activas", 1);
        u.put("permiso_notif_preguntado", 0);
        u.put("fecha_registro", ahora);
        db.insert(TABLA_USUARIOS, null, u);

        insertarConsejo(db, "local_1", "Pausa consciente",
                "Haz una pausa de 3 minutos entre bloques de estudio y respira profundo.",
                "Respiración", ahora);
        insertarConsejo(db, "local_2", "Divide tus pendientes",
                "Fraccionar un proyecto grande en pasos de 25 minutos reduce la ansiedad académica.",
                "Organización", ahora);
        insertarConsejo(db, "local_3", "Descanso saludable",
                "Dormir bien consolida tu memoria y te ayuda a regular el estrés antes de un examen.",
                "Bienestar", ahora);
    }

    private void insertarConsejo(SQLiteDatabase db, String idRemoto, String titulo,
                                 String contenido, String categoria, String fecha) {
        ContentValues cv = new ContentValues();
        cv.put("id_remoto", idRemoto);
        cv.put("titulo", titulo);
        cv.put("contenido", contenido);
        cv.put("categoria", categoria);
        cv.put("fecha_actualizacion", fecha);
        db.insert(TABLA_CONSEJOS, null, cv);
    }
}
