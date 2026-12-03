package com.example.proyecto_mobiles.datos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;

import com.example.proyecto_mobiles.datos.local.BaseDatosEmocionalHelper;
import com.example.proyecto_mobiles.datos.remoto.ServicioWebVolley;
import com.example.proyecto_mobiles.modelo.ConsejoDiario;
import com.example.proyecto_mobiles.modelo.ContactoConfianza;
import com.example.proyecto_mobiles.modelo.EvaluacionChecking;
import com.example.proyecto_mobiles.modelo.EventoCalendario;
import com.example.proyecto_mobiles.modelo.NotificacionApp;
import com.example.proyecto_mobiles.modelo.RegistroEmocional;
import com.example.proyecto_mobiles.modelo.Usuario;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;
import com.example.proyecto_mobiles.ui.util.FechasCalendarioUtil;
import com.example.proyecto_mobiles.ui.util.GestorNotificaciones;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class RepositorioEmocional {







    public interface CallbackResultado<T> {
        void alCompletar(T resultado);
    }

    public static class EstadisticasReales {
        public int[] conteoEmociones = new int[5];
        public float[] porcentajesEmociones = new float[5];
        public int totalRegistrosEmocionales;
        public int totalQuizFast;
        public int totalCheckings;
        public int totalRespiraciones;
        public int totalEjercicios;
        public int minutosRespiracion;
        public int progresoEjerciciosPct;
    }

    public static class MarcasCalendario {
        public Set<String> diasEmociones = new HashSet<>();
        public Set<String> diasRespiracion = new HashSet<>();
        public Set<String> diasEjercicios = new HashSet<>();
        public List<EventoCalendario> eventosPersonales = new ArrayList<>();
    }

    private static RepositorioEmocional instancia;

    private final Context contextoApp;
    private final BaseDatosEmocionalHelper bdHelper;
    private final ServicioWebVolley servicioWeb;
    private final ExecutorService ejecutor = Executors.newSingleThreadExecutor();
    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());
    private final AtomicBoolean sincronizando = new AtomicBoolean(false);
    private final Set<String> registrosEnVuelo = Collections.synchronizedSet(new HashSet<>());
    private long ultimaDescargaConsejosMs = 0L;

    private RepositorioEmocional(Context contexto) {
        this.contextoApp = contexto.getApplicationContext();
        this.bdHelper = BaseDatosEmocionalHelper.obtenerInstancia(this.contextoApp);
        this.servicioWeb = new ServicioWebVolley(this.contextoApp);
    }

    public static synchronized RepositorioEmocional obtenerInstancia(Context contexto) {
        if (instancia == null) {
            instancia = new RepositorioEmocional(contexto);
        }
        return instancia;
    }

    // Usuarios, autenticación y privacidad

    public void obtenerUsuarioActivo(CallbackResultado<Usuario> callback) {
        ejecutor.execute(() -> publicar(callback, consultarUsuarioActivoSincrono()));
    }

    public void estaPerfilCompleto(CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            Usuario u = consultarUsuarioActivoSincrono();
            publicar(callback, u != null && u.estaPerfilCompleto());
        });
    }

    public void iniciarSesion(String usuarioOCorreo, String contrasenaOriginal, CallbackResultado<Usuario> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            String entrada = usuarioOCorreo == null ? "" : usuarioOCorreo.trim().replace("@", "");
            String clave = contrasenaOriginal == null ? "" : contrasenaOriginal;
            Usuario encontrado = null;

            try (Cursor c = db.rawQuery(
                    "SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_USUARIOS
                            + " WHERE (LOWER(nombre_usuario) = LOWER(?) OR LOWER(correo) = LOWER(?))"
                            + " AND contrasena = ? LIMIT 1",
                    new String[]{entrada, entrada, clave})) {
                if (c.moveToFirst()) {
                    encontrado = mapearUsuario(c);
                }
            }

            if (encontrado != null) {
                db.beginTransaction();
                try {
                    db.execSQL("UPDATE " + BaseDatosEmocionalHelper.TABLA_USUARIOS + " SET sesion_activa = 0");
                    ContentValues cv = new ContentValues();
                    cv.put("sesion_activa", 1);
                    db.update(BaseDatosEmocionalHelper.TABLA_USUARIOS, cv, "id_usuario = ?",
                            new String[]{String.valueOf(encontrado.idUsuario)});
                    db.setTransactionSuccessful();
                    encontrado.sesionActiva = true;
                } finally {
                    db.endTransaction();
                }
            }
            publicar(callback, encontrado);
        });
    }

    // Evita sobrescribir cuentas existentes al registrar usuarios nuevos
    public void registrarUsuario(Usuario nuevo, CallbackResultado<Long> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            long idCreado = -1L;
            db.beginTransaction();
            try {
                String baseUsuario = nuevo.nombreUsuario.replaceAll("[^a-zA-Z0-9_]", "");
                if (baseUsuario.isEmpty()) baseUsuario = "estudiante";
                String usuarioFinal = generarNombreUsuarioUnico(db, baseUsuario);
                nuevo.nombreUsuario = usuarioFinal;

                db.execSQL("UPDATE " + BaseDatosEmocionalHelper.TABLA_USUARIOS + " SET sesion_activa = 0");

                ContentValues cv = new ContentValues();
                cv.put("nombre", nuevo.nombre);
                cv.put("nombre_usuario", usuarioFinal);
                cv.put("correos", nuevo.correo);
                cv.put("fecha_nacimiento", nuevo.fechaNacimiento);
                cv.put("telefono", "");
                cv.put("direccion", "");
                cv.put("institucion", "");
                cv.put("contrasena", nuevo.contrasena);
                cv.put("sesion_activa", 1);
                cv.put("notificaciones_activas", 1);
                cv.put("permiso_notif_preguntado", 0);
                cv.put("fecha_registro", FechasCalendarioUtil.fechaHoraActualLocal());

                idCreado = db.insert(BaseDatosEmocionalHelper.TABLA_USUARIOS, null, cv);
                if (idCreado > 0) {
                    db.setTransactionSuccessful();
                }
            } finally {
                db.endTransaction();
            }
            publicar(callback, idCreado);
            if (idCreado > 0) {
                if (servicioWeb.hayConexionInternet()) {
                    servicioWeb.enviarEntidadRemota("usr", nuevo.nombre,
                            nuevo.correo + " | nacimiento=" + nuevo.fechaNacimiento,
                            idCreado, idCreado, new ServicioWebVolley.CallbackOperacion() {
                                @Override
                                public void alCompletar(String idRemoto) {
                                }

                                @Override
                                public void alOcurrirError(String mensajeError) {
                                }
                            });
                }
                sincronizarAutomaticamente();
            }
        });
    }

    public void actualizarUsuario(Usuario usuario, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("nombre", usuario.nombre != null ? usuario.nombre : "");
            cv.put("correo", usuario.correo != null ? usuario.correo : "");
            cv.put("fecha_nacimiento", usuario.fechaNacimiento != null ? usuario.fechaNacimiento : "");
            cv.put("telefono", usuario.telefono != null ? usuario.telefono : "");
            cv.put("direccion", usuario.direccion != null ? usuario.direccion : "");
            cv.put("institucion", usuario.institucion != null ? usuario.institucion : "");
            cv.put("notificaciones_activas", usuario.notificacionesActivas ? 1 : 0);
            cv.put("permiso_notif_preguntado", usuario.permisoNotifPreguntado ? 1 : 0);
            if (usuario.contrasena != null && !usuario.contrasena.isEmpty()) {
                cv.put("contrasena", usuario.contrasena);
            }
            int filas = db.update(BaseDatosEmocionalHelper.TABLA_USUARIOS, cv,
                    "id_usuario = ?", new String[]{String.valueOf(usuario.idUsuario)});
            publicar(callback, filas > 0);

            if (filas > 0 && servicioWeb.hayConexionInternet()) {
                servicioWeb.actualizarEntidadRemota("usr_" + usuario.idUsuario, usuario.nombre,
                        usuario.institucion + " | " + usuario.telefono, usuario.idUsuario,
                        new ServicioWebVolley.CallbackOperacion() {
                            @Override
                            public void alCompletar(String idRemoto) {
                            }

                            @Override
                            public void alOcurrirError(String mensajeError) {
                            }
                        });
            }
        });
    }

    public void guardarDecisionNotificaciones(boolean activas, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            Usuario u = consultarUsuarioActivoSincrono();
            if (u == null) {
                publicar(callback, false);
                return;
            }
            u.notificacionesActivas = activas;
            u.permisoNotifPreguntado = true;
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put("notificaciones_activas", activas ? 1 : 0);
                cv.put("permiso_notif_preguntado", 1);
                db.update(BaseDatosEmocionalHelper.TABLA_USUARIOS, cv, "id_usuario = ?",
                        new String[]{String.valueOf(u.idUsuario)});

                if (activas) {
                    crearNotificacionInterna(db, u, "Bienvenido a tu espacio de bienestar",
                            "Recibirás recordatorios suaves de respiración, eventos del calendario y registro emocional.",
                            "Consejo", false);
                    if (!u.estaPerfilCompleto()) {
                        crearNotificacionInterna(db, u, "Completa tu información personal",
                                "Agrega tu teléfono e institución desde Configuración > Privacidad.",
                                "Perfil", false);
                    }
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            publicar(callback, true);
            sincronizarAutomaticamente();
        });
    }

    public void cerrarSesion(CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            db.execSQL("UPDATE " + BaseDatosEmocionalHelper.TABLA_USUARIOS + " SET sesion_activa = 0");
            publicar(callback, true);
        });
    }

    // Emotional Quiz Fast

    public void guardarEmocionRapida(String emocion, CallbackResultado<RegistroEmocional> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;

            RegistroEmocional reg = new RegistroEmocional();
            reg.idUsuario = idUsuario;
            reg.estadoEmocional = emocion;
            reg.intensidad = EmocionesUtil.obtenerIndice(emocion) + 1;
            reg.notaEmocion = "Registro rápido: " + emocion;
            reg.cargaAcademica = "";
            reg.reflexion = "";
            reg.origen = "Emotional Quiz Fast";
            reg.fechaHora = FechasCalendarioUtil.fechaHoraActualLocal();
            reg.sincronizado = false;

            SQLiteDatabase db = bdHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put("id_usuario", reg.idUsuario);
                cv.put("estado_emocional", reg.estadoEmocional);
                cv.put("intensidad", reg.intensidad);
                cv.put("nota_emocion", reg.notaEmocion);
                cv.put("carga_academica", reg.cargaAcademica);
                cv.put("reflexion", reg.reflexion);
                cv.put("origen", reg.origen);
                cv.put("fecha_hora", reg.fechaHora);
                cv.put("sincronizado", 0);

                reg.idRegistro = db.insert(BaseDatosEmocionalHelper.TABLA_REGISTROS, null, cv);

                if (activo != null && activo.notificacionesActivas
                        && (EmocionesUtil.ANSIEDAD.equals(emocion) || EmocionesUtil.ENOJO.equals(emocion))) {
                    crearNotificacionInterna(db, activo, "Pausa de respiración recomendada",
                            "Registraste " + emocion.toLowerCase(Locale.ROOT)
                                    + ". Un ejercicio breve de respiración puede ayudarte a recuperar calma.",
                            "Respiración", true);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }

            publicar(callback, reg);
            sincronizarAutomaticamente();
        });
    }

    public void obtenerHistorialEmociones(String filtroMes, CallbackResultado<List<RegistroEmocional>> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            List<RegistroEmocional> lista = new ArrayList<>();

            StringBuilder sql = new StringBuilder("SELECT * FROM ")
                    .append(BaseDatosEmocionalHelper.TABLA_REGISTROS)
                    .append(" WHERE id_usuario = ? ");
            List<String> args = new ArrayList<>();
            args.add(String.valueOf(idUsuario));

            if (filtroMes != null && !filtroMes.isEmpty() && !filtroMes.equals("Todos")) {
                sql.append(" AND fecha_hora LIKE ? ");
                args.add("%-" + filtroMes + "-%");
            }
            sql.append(" ORDER BY id_registro DESC");

            try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
                while (c.moveToNext()) {
                    lista.add(mapearRegistro(c));
                }
            }
            publicar(callback, lista);
        });
    }

    public void eliminarRegistroEmocional(RegistroEmocional registro, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            int filas = db.delete(BaseDatosEmocionalHelper.TABLA_REGISTROS,
                    "id_registro = ?", new String[]{String.valueOf(registro.idRegistro)});
            publicar(callback, filas > 0);
            if (filas > 0 && registro.idRemoto != null && servicioWeb.hayConexionInternet()) {
                servicioWeb.eliminarRecursoRemoto(registro.idRemoto, new ServicioWebVolley.CallbackOperacion() {
                    @Override
                    public void alCompletar(String idRemoto) {
                    }

                    @Override
                    public void alOcurrirError(String mensajeError) {
                    }
                });
            }
        });
    }

    // Checking (10 preguntas)

    public void guardarEvaluacionChecking(String emocion, String resumenResultado,
                                          String respuestasMultiplesJson, String respuestasAbiertasJson,
                                          CallbackResultado<Long> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            String ahora = FechasCalendarioUtil.fechaHoraActualLocal();
            long id;

            SQLiteDatabase db = bdHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put("id_usuario", idUsuario);
                cv.put("emocion", emocion);
                cv.put("resumen_resultado", resumenResultado);
                cv.put("respuestas_multiples_json", respuestasMultiplesJson);
                cv.put("respuestas_abiertas_json", respuestasAbiertasJson);
                cv.put("fecha_hora", ahora);
                cv.put("sincronizado", 0);
                id = db.insert(BaseDatosEmocionalHelper.TABLA_CHECKING, null, cv);

                if (activo != null && activo.notificacionesActivas) {
                    crearNotificacionInterna(db, activo, "Checking emocional registrado",
                            "Guardaste tu evaluación (" + emocion + "). Consulta el detalle completo en Historial.",
                            "Emoción", false);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }

            publicar(callback, id);
            sincronizarAutomaticamente();
        });
    }

    public void obtenerHistorialChecking(String filtroMes, CallbackResultado<List<EvaluacionChecking>> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            List<EvaluacionChecking> lista = new ArrayList<>();

            StringBuilder sql = new StringBuilder("SELECT * FROM ")
                    .append(BaseDatosEmocionalHelper.TABLA_CHECKING)
                    .append(" WHERE id_usuario = ? ");
            List<String> args = new ArrayList<>();
            args.add(String.valueOf(idUsuario));

            if (filtroMes != null && !filtroMes.isEmpty() && !filtroMes.equals("Todos")) {
                sql.append(" AND fecha_hora LIKE ? ");
                args.add("%-" + filtroMes + "-%");
            }
            sql.append(" ORDER BY id_evaluacion DESC");

            try (Cursor c = db.rawQuery(sql.toString(), args.toArray(new String[0]))) {
                while (c.moveToNext()) {
                    lista.add(mapearChecking(c));
                }
            }
            publicar(callback, lista);
        });
    }

    public void obtenerCheckingPorId(long idEvaluacion, CallbackResultado<EvaluacionChecking> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            EvaluacionChecking encontrado = null;
            try (Cursor c = db.rawQuery("SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_CHECKING
                    + " WHERE id_evaluacion = ? LIMIT 1", new String[]{String.valueOf(idEvaluacion)})) {
                if (c.moveToFirst()) encontrado = mapearChecking(c);
            }
            publicar(callback, encontrado);
        });
    }

    public void eliminarEvaluacionChecking(EvaluacionChecking eval, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            int filas = db.delete(BaseDatosEmocionalHelper.TABLA_CHECKING,
                    "id_evaluacion = ?", new String[]{String.valueOf(eval.idEvaluacion)});
            publicar(callback, filas > 0);
            if (filas > 0 && eval.idRemoto != null && servicioWeb.hayConexionInternet()) {
                servicioWeb.eliminarRecursoRemoto(eval.idRemoto, new ServicioWebVolley.CallbackOperacion() {
                    @Override
                    public void alCompletar(String idRemoto) {
                    }

                    @Override
                    public void alOcurrirError(String mensajeError) {
                    }
                });
            }
        });
    }

    // Actividades, eventos personales y notificaciones

    public void registrarActividad(String tipo, String nombre, int duracionSegundos, CallbackResultado<Long> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            long id;

            SQLiteDatabase db = bdHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put("id_usuario", idUsuario);
                cv.put("tipo", tipo);
                cv.put("nombre", nombre);
                cv.put("duracion_segundos", Math.max(5, duracionSegundos));
                cv.put("fecha_hora", FechasCalendarioUtil.fechaHoraActualLocal());
                cv.put("sincronizado", 0);
                id = db.insert(BaseDatosEmocionalHelper.TABLA_ACTIVIDADES, null, cv);

                if (activo != null && activo.notificacionesActivas) {
                    crearNotificacionInterna(db, activo, "Actividad completada",
                            "Completaste: " + nombre + ". Tu progreso ya se refleja en Estadísticas.",
                            "Actividad", false);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }

            publicar(callback, id);
            sincronizarAutomaticamente();
        });
    }

    public void guardarEventoCalendario(String fechaInicio, String fechaFin, String descripcion,
                                        String colorHex, CallbackResultado<EventoCalendario> callback) {
        ejecutor.execute(() -> {
            if (!FechasCalendarioUtil.esFechaIsoValida(fechaInicio)
                    || !FechasCalendarioUtil.esFechaIsoValida(fechaFin)) {
                publicar(callback, null);
                return;
            }
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;

            EventoCalendario ev = new EventoCalendario();
            ev.idUsuario = idUsuario;
            ev.fechaInicio = fechaInicio;
            ev.fechaFin = fechaFin.compareTo(fechaInicio) < 0 ? fechaInicio : fechaFin;
            ev.descripcion = descripcion;
            ev.colorHex = colorHex;
            ev.sincronizado = false;

            SQLiteDatabase db = bdHelper.getWritableDatabase();
            db.beginTransaction();
            try {
                ContentValues cv = new ContentValues();
                cv.put("id_usuario", ev.idUsuario);
                cv.put("fecha_inicio", ev.fechaInicio);
                cv.put("fecha_fin", ev.fechaFin);
                cv.put("descripcion", ev.descripcion);
                cv.put("color_hex", ev.colorHex);
                cv.put("sincronizado", 0);
                ev.idEvento = db.insert(BaseDatosEmocionalHelper.TABLA_EVENTOS, null, cv);

                if (activo != null && activo.notificacionesActivas) {
                    String rango = ev.fechaInicio.equals(ev.fechaFin)
                            ? ev.fechaInicio : (ev.fechaInicio + " a " + ev.fechaFin);
                    crearNotificacionInterna(db, activo, "Nuevo evento en tu calendario",
                            descripcion + " (" + rango + ").",
                            "Calendario", true);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }

            publicar(callback, ev);
            sincronizarAutomaticamente();
        });
    }

    public void eliminarEventoCalendario(EventoCalendario evento, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            int filas = db.delete(BaseDatosEmocionalHelper.TABLA_EVENTOS,
                    "id_evento = ?", new String[]{String.valueOf(evento.idEvento)});
            publicar(callback, filas > 0);
            if (filas > 0 && evento.idRemoto != null && servicioWeb.hayConexionInternet()) {
                servicioWeb.eliminarRecursoRemoto(evento.idRemoto, new ServicioWebVolley.CallbackOperacion() {
                    @Override
                    public void alCompletar(String idRemoto) {
                    }

                    @Override
                    public void alOcurrirError(String mensajeError) {
                    }
                });
            }
        });
    }

    public void obtenerMarcasCalendario(CallbackResultado<MarcasCalendario> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            MarcasCalendario marcas = new MarcasCalendario();

            extraerFechas(db, "SELECT fecha_hora FROM " + BaseDatosEmocionalHelper.TABLA_REGISTROS
                    + " WHERE id_usuario = ?", idUsuario, marcas.diasEmociones);
            extraerFechas(db, "SELECT fecha_hora FROM " + BaseDatosEmocionalHelper.TABLA_CHECKING
                    + " WHERE id_usuario = ?", idUsuario, marcas.diasEmociones);
            extraerFechas(db, "SELECT fecha_hora FROM " + BaseDatosEmocionalHelper.TABLA_ACTIVIDADES
                    + " WHERE id_usuario = ? AND tipo = 'Respiración'", idUsuario, marcas.diasRespiracion);
            extraerFechas(db, "SELECT fecha_hora FROM " + BaseDatosEmocionalHelper.TABLA_ACTIVIDADES
                    + " WHERE id_usuario = ? AND tipo = 'Ejercicio'", idUsuario, marcas.diasEjercicios);

            try (Cursor c = db.rawQuery("SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_EVENTOS
                    + " WHERE id_usuario = ? ORDER BY fecha_inicio ASC", new String[]{String.valueOf(idUsuario)})) {
                while (c.moveToNext()) {
                    marcas.eventosPersonales.add(mapearEvento(c));
                }
            }
            publicar(callback, marcas);
        });
    }

    public void obtenerNotificaciones(CallbackResultado<List<NotificacionApp>> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            List<NotificacionApp> lista = new ArrayList<>();
            try (Cursor c = db.rawQuery("SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_NOTIFICACIONES
                    + " WHERE id_usuario = ? ORDER BY id_notificacion DESC", new String[]{String.valueOf(idUsuario)})) {
                while (c.moveToNext()) lista.add(mapearNotificacion(c));
            }
            publicar(callback, lista);
        });
    }

    public void contarNotificacionesNoLeidas(CallbackResultado<Integer> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            int total = 0;
            try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + BaseDatosEmocionalHelper.TABLA_NOTIFICACIONES
                    + " WHERE id_usuario = ? AND leida = 0", new String[]{String.valueOf(idUsuario)})) {
                if (c.moveToFirst()) total = c.getInt(0);
            }
            publicar(callback, total);
        });
    }

    public void marcarNotificacionLeida(long idNotificacion, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("leida", 1);
            int filas = db.update(BaseDatosEmocionalHelper.TABLA_NOTIFICACIONES, cv,
                    "id_notificacion = ?", new String[]{String.valueOf(idNotificacion)});
            publicar(callback, filas > 0);
        });
    }

    public void marcarTodasNotificacionesLeidas(CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("leida", 1);
            int filas = db.update(BaseDatosEmocionalHelper.TABLA_NOTIFICACIONES, cv,
                    "id_usuario = ? AND leida = 0", new String[]{String.valueOf(idUsuario)});
            publicar(callback, filas > 0);
        });
    }

    private void crearNotificacionInterna(SQLiteDatabase db, Usuario usuario, String titulo,
                                          String mensaje, String tipo, boolean enviarAlSistema) {
        if (usuario == null || !usuario.notificacionesActivas) return;
        ContentValues cv = new ContentValues();
        cv.put("id_usuario", usuario.idUsuario);
        cv.put("titulo", titulo);
        cv.put("mensaje", mensaje);
        cv.put("tipo", tipo);
        cv.put("fecha_hora", FechasCalendarioUtil.fechaHoraActualLocal());
        cv.put("leida", 0);
        cv.put("sincronizado", 0);
        long id = db.insert(BaseDatosEmocionalHelper.TABLA_NOTIFICACIONES, null, cv);

        if (enviarAlSistema && id > 0) {
            GestorNotificaciones.mostrarNotificacionSistema(contextoApp, (int) id, titulo, mensaje);
        }
    }

    // Estadísticas, consejos y contactos

    public void obtenerEstadisticasReales(String filtroOrigen, CallbackResultado<EstadisticasReales> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            EstadisticasReales est = new EstadisticasReales();

            if (!"Checking".equals(filtroOrigen)) {
                try (Cursor c = db.rawQuery("SELECT estado_emocional FROM " + BaseDatosEmocionalHelper.TABLA_REGISTROS
                        + " WHERE id_usuario = ?", new String[]{String.valueOf(idUsuario)})) {
                    while (c.moveToNext()) {
                        int idx = EmocionesUtil.obtenerIndice(c.getString(0));
                        if (idx >= 0) {
                            est.conteoEmociones[idx]++;
                            est.totalQuizFast++;
                            est.totalRegistrosEmocionales++;
                        }
                    }
                }
            }

            if (!"QuizFast".equals(filtroOrigen)) {
                try (Cursor c = db.rawQuery("SELECT emocion FROM " + BaseDatosEmocionalHelper.TABLA_CHECKING
                        + " WHERE id_usuario = ?", new String[]{String.valueOf(idUsuario)})) {
                    while (c.moveToNext()) {
                        int idx = EmocionesUtil.obtenerIndice(c.getString(0));
                        if (idx >= 0) {
                            est.conteoEmociones[idx]++;
                            est.totalCheckings++;
                            est.totalRegistrosEmocionales++;
                        }
                    }
                }
            } else {
                try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + BaseDatosEmocionalHelper.TABLA_CHECKING
                        + " WHERE id_usuario = ?", new String[]{String.valueOf(idUsuario)})) {
                    if (c.moveToFirst()) est.totalCheckings = c.getInt(0);
                }
            }

            if (est.totalRegistrosEmocionales > 0) {
                for (int i = 0; i < 5; i++) {
                    est.porcentajesEmociones[i] = (est.conteoEmociones[i] * 100f) / est.totalRegistrosEmocionales;
                }
            }

            int totalSegResp = 0;
            try (Cursor c = db.rawQuery("SELECT tipo, duracion_segundos FROM " + BaseDatosEmocionalHelper.TABLA_ACTIVIDADES
                    + " WHERE id_usuario = ?", new String[]{String.valueOf(idUsuario)})) {
                while (c.moveToNext()) {
                    String tipo = c.getString(0);
                    int seg = c.getInt(1);
                    if ("Respiración".equalsIgnoreCase(tipo)) {
                        est.totalRespiraciones++;
                        totalSegResp += seg;
                    } else {
                        est.totalEjercicios++;
                    }
                }
            }
            est.minutosRespiracion = totalSegResp > 0 ? Math.max(1, Math.round(totalSegResp / 60f)) : 0;
            est.progresoEjerciciosPct = Math.min(100, (est.totalRespiraciones + est.totalEjercicios) * 20);
            publicar(callback, est);
        });
    }

    public void obtenerConsejosLocales(CallbackResultado<List<ConsejoDiario>> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            List<ConsejoDiario> lista = new ArrayList<>();
            try (Cursor c = db.rawQuery("SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_CONSEJOS
                    + " ORDER BY id_consejo DESC", null)) {
                while (c.moveToNext()) {
                    ConsejoDiario consejo = new ConsejoDiario();
                    consejo.idConsejo = c.getLong(c.getColumnIndexOrThrow("id_consejo"));
                    consejo.idRemoto = c.getString(c.getColumnIndexOrThrow("id_remoto"));
                    consejo.titulo = c.getString(c.getColumnIndexOrThrow("titulo"));
                    consejo.contenido = c.getString(c.getColumnIndexOrThrow("contenido"));
                    consejo.categoria = c.getString(c.getColumnIndexOrThrow("categoria"));
                    consejo.fechaActualizacion = c.getString(c.getColumnIndexOrThrow("fecha_actualizacion"));
                    lista.add(consejo);
                }
            }
            publicar(callback, lista);
        });
    }

    public void obtenerContactos(CallbackResultado<List<ContactoConfianza>> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            SQLiteDatabase db = bdHelper.getReadableDatabase();
            List<ContactoConfianza> lista = new ArrayList<>();
            try (Cursor c = db.rawQuery("SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_CONTACTOS
                    + " WHERE id_usuario = ? ORDER BY id_contacto ASC", new String[]{String.valueOf(idUsuario)})) {
                while (c.moveToNext()) lista.add(mapearContacto(c));
            }
            publicar(callback, lista);
        });
    }

    public void guardarContacto(String nombre, String telefono, String relacion, CallbackResultado<ContactoConfianza> callback) {
        ejecutor.execute(() -> {
            Usuario activo = consultarUsuarioActivoSincrono();
            long idUsuario = activo != null ? activo.idUsuario : 1L;
            ContactoConfianza contacto = new ContactoConfianza();
            contacto.idUsuario = idUsuario;
            contacto.nombre = nombre;
            contacto.telefono = telefono;
            contacto.relacion = relacion;

            SQLiteDatabase db = bdHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("id_usuario", idUsuario);
            cv.put("nombre", nombre);
            cv.put("telefono", telefono);
            cv.put("relacion", relacion);
            cv.put("sincronizado", 0);
            contacto.idContacto = db.insert(BaseDatosEmocionalHelper.TABLA_CONTACTOS, null, cv);
            publicar(callback, contacto);
            sincronizarAutomaticamente();
        });
    }

    public void actualizarContacto(ContactoConfianza contacto, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("nombre", contacto.nombre);
            cv.put("telefono", contacto.telefono);
            cv.put("relacion", contacto.relacion);
            cv.put("sincronizado", 0);
            int filas = db.update(BaseDatosEmocionalHelper.TABLA_CONTACTOS, cv,
                    "id_contacto = ?", new String[]{String.valueOf(contacto.idContacto)});
            publicar(callback, filas > 0);
            if (filas > 0 && servicioWeb.hayConexionInternet()) {
                servicioWeb.actualizarEntidadRemota(contacto.idRemoto, contacto.nombre, contacto.telefono,
                        contacto.idUsuario, new ServicioWebVolley.CallbackOperacion() {
                            @Override
                            public void alCompletar(String idRemoto) {
                                marcarSincronizadoTabla(BaseDatosEmocionalHelper.TABLA_CONTACTOS,
                                        "id_contacto", contacto.idContacto, idRemoto);
                            }

                            @Override
                            public void alOcurrirError(String mensajeError) {
                            }
                        });
            }
        });
    }

    public void eliminarContacto(ContactoConfianza contacto, CallbackResultado<Boolean> callback) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            int filas = db.delete(BaseDatosEmocionalHelper.TABLA_CONTACTOS,
                    "id_contacto = ?", new String[]{String.valueOf(contacto.idContacto)});
            publicar(callback, filas > 0);
            if (filas > 0 && contacto.idRemoto != null && servicioWeb.hayConexionInternet()) {
                servicioWeb.eliminarRecursoRemoto(contacto.idRemoto, new ServicioWebVolley.CallbackOperacion() {
                    @Override
                    public void alCompletar(String idRemoto) {
                    }

                    @Override
                    public void alOcurrirError(String mensajeError) {
                    }
                });
            }
        });
    }

    // Sincronización automática con control de registros en vuelo

    public void sincronizarAutomaticamente() {
        if (!servicioWeb.hayConexionInternet()) return;
        if (!sincronizando.compareAndSet(false, true)) return;

        ejecutor.execute(() -> {
            try {
                long ahora = System.currentTimeMillis();
                if (ahora - ultimaDescargaConsejosMs > 300_000L) {
                    ultimaDescargaConsejosMs = ahora;
                    servicioWeb.obtenerConsejosRemotos(new ServicioWebVolley.CallbackConsejos() {
                        @Override
                        public void alObtenerConsejos(List<ConsejoDiario> consejos) {
                            ejecutor.execute(() -> {
                                SQLiteDatabase db = bdHelper.getWritableDatabase();
                                db.beginTransaction();
                                try {
                                    for (ConsejoDiario item : consejos) {
                                        ContentValues cv = new ContentValues();
                                        cv.put("id_remoto", item.idRemoto);
                                        cv.put("titulo", item.titulo);
                                        cv.put("contenido", item.contenido);
                                        cv.put("categoria", item.categoria);
                                        cv.put("fecha_actualizacion", item.fechaActualizacion);
                                        db.insertWithOnConflict(BaseDatosEmocionalHelper.TABLA_CONSEJOS,
                                                null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                                    }
                                    db.setTransactionSuccessful();
                                } finally {
                                    db.endTransaction();
                                }
                            });
                        }

                        @Override
                        public void alOcurrirError(String mensajeError) {
                            ultimaDescargaConsejosMs = 0L;
                        }
                    });
                }

                sincronizarTablaPendiente(BaseDatosEmocionalHelper.TABLA_REGISTROS, "id_registro", "estado_emocional", "nota_emocion", "reg");
                sincronizarTablaPendiente(BaseDatosEmocionalHelper.TABLA_CHECKING, "id_evaluacion", "emocion", "resumen_resultado", "chk");
                sincronizarTablaPendiente(BaseDatosEmocionalHelper.TABLA_ACTIVIDADES, "id_actividad", "tipo", "nombre", "act");
                sincronizarTablaPendiente(BaseDatosEmocionalHelper.TABLA_EVENTOS, "id_evento", "fecha_inicio", "descripcion", "evt");
                sincronizarTablaPendiente(BaseDatosEmocionalHelper.TABLA_NOTIFICACIONES, "id_notificacion", "titulo", "mensaje", "ntf");
                sincronizarTablaPendiente(BaseDatosEmocionalHelper.TABLA_CONTACTOS, "id_contacto", "nombre", "telefono", "cnt");
            } finally {
                sincronizando.set(false);
            }
        });
    }

    private void sincronizarTablaPendiente(String tabla, String colId, String colTitulo,
                                           String colDetalle, String prefijo) {
        SQLiteDatabase db = bdHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT " + colId + ", id_usuario, " + colTitulo + ", " + colDetalle
                + " FROM " + tabla + " WHERE sincronizado = 0 LIMIT 10", null)) {
            while (c.moveToNext()) {
                long idLocal = c.getLong(0);
                String claveVuelo = prefijo + "_" + idLocal;
                if (!registrosEnVuelo.add(claveVuelo)) {
                    continue; // Ya existe una petición en curso para este registro
                }
                long idUsr = c.getLong(1);
                String titulo = c.getString(2);
                String detalle = c.getString(3);
                servicioWeb.enviarEntidadRemota(prefijo, titulo, detalle, idUsr, idLocal,
                        new ServicioWebVolley.CallbackOperacion() {
                            @Override
                            public void alCompletar(String idRemoto) {
                                marcarSincronizadoTabla(tabla, colId, idLocal, idRemoto);
                                registrosEnVuelo.remove(claveVuelo);
                            }

                            @Override
                            public void alOcurrirError(String mensajeError) {
                                registrosEnVuelo.remove(claveVuelo);
                            }
                        });
            }
        }
    }

    private void marcarSincronizadoTabla(String tabla, String colId, long idLocal, String idRemoto) {
        ejecutor.execute(() -> {
            SQLiteDatabase db = bdHelper.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("sincronizado", 1);
            cv.put("id_remoto", idRemoto);
            db.update(tabla, cv, colId + " = ?", new String[]{String.valueOf(idLocal)});
        });
    }

    // Auxiliares y mapeadores SQLite

    private String generarNombreUsuarioUnico(SQLiteDatabase db, String base) {
        String candidato = base;
        int sufijo = 1;
        while (existeNombreUsuario(db, candidato)) {
            candidato = base + sufijo;
            sufijo++;
        }
        return candidato;
    }

    private boolean existeNombreUsuario(SQLiteDatabase db, String nombreUsuario) {
        try (Cursor c = db.rawQuery("SELECT 1 FROM " + BaseDatosEmocionalHelper.TABLA_USUARIOS
                + " WHERE LOWER(nombre_usuario) = LOWER(?) LIMIT 1", new String[]{nombreUsuario})) {
            return c.moveToFirst();
        }
    }

    private void extraerFechas(SQLiteDatabase db, String sql, long idUsuario, Set<String> destino) {
        try (Cursor c = db.rawQuery(sql, new String[]{String.valueOf(idUsuario)})) {
            while (c.moveToNext()) {
                String soloFecha = FechasCalendarioUtil.extraerSoloFecha(c.getString(0));
                if (!soloFecha.isEmpty()) destino.add(soloFecha);
            }
        }
    }

    private Usuario consultarUsuarioActivoSincrono() {
        SQLiteDatabase db = bdHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT * FROM " + BaseDatosEmocionalHelper.TABLA_USUARIOS
                + " ORDER BY sesion_activa DESC, id_usuario ASC LIMIT 1", null)) {
            if (c.moveToFirst()) return mapearUsuario(c);
        }
        return null;
    }

    private Usuario mapearUsuario(Cursor c) {
        Usuario u = new Usuario();
        u.idUsuario = c.getLong(c.getColumnIndexOrThrow("id_usuario"));
        u.nombre = c.getString(c.getColumnIndexOrThrow("nombre"));
        u.nombreUsuario = c.getString(c.getColumnIndexOrThrow("nombre_usuario"));
        u.correo = c.getString(c.getColumnIndexOrThrow("correo"));
        u.fechaNacimiento = c.getString(c.getColumnIndexOrThrow("fecha_nacimiento"));
        u.telefono = c.getString(c.getColumnIndexOrThrow("telefono"));
        u.direccion = c.getString(c.getColumnIndexOrThrow("direccion"));
        u.institucion = c.getString(c.getColumnIndexOrThrow("institucion"));
        u.contrasena = c.getString(c.getColumnIndexOrThrow("contrasena"));
        u.sesionActiva = c.getInt(c.getColumnIndexOrThrow("sesion_activa")) == 1;
        u.notificacionesActivas = c.getInt(c.getColumnIndexOrThrow("notificaciones_activas")) == 1;
        u.permisoNotifPreguntado = c.getInt(c.getColumnIndexOrThrow("permiso_notif_preguntado")) == 1;
        u.fechaRegistro = c.getString(c.getColumnIndexOrThrow("fecha_registro"));
        return u;
    }

    private RegistroEmocional mapearRegistro(Cursor c) {
        RegistroEmocional r = new RegistroEmocional();
        r.idRegistro = c.getLong(c.getColumnIndexOrThrow("id_registro"));
        r.idUsuario = c.getLong(c.getColumnIndexOrThrow("id_usuario"));
        r.estadoEmocional = c.getString(c.getColumnIndexOrThrow("estado_emocional"));
        r.intensidad = c.getInt(c.getColumnIndexOrThrow("intensidad"));
        r.notaEmocion = c.getString(c.getColumnIndexOrThrow("nota_emocion"));
        r.cargaAcademica = c.getString(c.getColumnIndexOrThrow("carga_academica"));
        r.reflexion = c.getString(c.getColumnIndexOrThrow("reflexion"));
        r.origen = c.getString(c.getColumnIndexOrThrow("origen"));
        r.fechaHora = c.getString(c.getColumnIndexOrThrow("fecha_hora"));
        r.idRemoto = c.getString(c.getColumnIndexOrThrow("id_remoto"));
        r.sincronizado = c.getInt(c.getColumnIndexOrThrow("sincronizado")) == 1;
        return r;
    }

    private EvaluacionChecking mapearChecking(Cursor c) {
        EvaluacionChecking e = new EvaluacionChecking();
        e.idEvaluacion = c.getLong(c.getColumnIndexOrThrow("id_evaluacion"));
        e.idUsuario = c.getLong(c.getColumnIndexOrThrow("id_usuario"));
        e.emocion = c.getString(c.getColumnIndexOrThrow("emocion"));
        e.resumenResultado = c.getString(c.getColumnIndexOrThrow("resumen_resultado"));
        e.respuestasMultiplesJson = c.getString(c.getColumnIndexOrThrow("respuestas_multiples_json"));
        e.respuestasAbiertasJson = c.getString(c.getColumnIndexOrThrow("respuestas_abiertas_json"));
        e.fechaHora = c.getString(c.getColumnIndexOrThrow("fecha_hora"));
        e.idRemoto = c.getString(c.getColumnIndexOrThrow("id_remoto"));
        e.sincronizado = c.getInt(c.getColumnIndexOrThrow("sincronizado")) == 1;
        return e;
    }

    private EventoCalendario mapearEvento(Cursor c) {
        EventoCalendario e = new EventoCalendario();
        e.idEvento = c.getLong(c.getColumnIndexOrThrow("id_evento"));
        e.idUsuario = c.getLong(c.getColumnIndexOrThrow("id_usuario"));
        e.fechaInicio = c.getString(c.getColumnIndexOrThrow("fecha_inicio"));
        e.fechaFin = c.getString(c.getColumnIndexOrThrow("fecha_fin"));
        e.descripcion = c.getString(c.getColumnIndexOrThrow("descripcion"));
        e.colorHex = c.getString(c.getColumnIndexOrThrow("color_hex"));
        e.idRemoto = c.getString(c.getColumnIndexOrThrow("id_remoto"));
        e.sincronizado = c.getInt(c.getColumnIndexOrThrow("sincronizado")) == 1;
        return e;
    }

    private NotificacionApp mapearNotificacion(Cursor c) {
        NotificacionApp n = new NotificacionApp();
        n.idNotificacion = c.getLong(c.getColumnIndexOrThrow("id_notificacion"));
        n.idUsuario = c.getLong(c.getColumnIndexOrThrow("id_usuario"));
        n.titulo = c.getString(c.getColumnIndexOrThrow("titulo"));
        n.mensaje = c.getString(c.getColumnIndexOrThrow("mensaje"));
        n.tipo = c.getString(c.getColumnIndexOrThrow("tipo"));
        n.fechaHora = c.getString(c.getColumnIndexOrThrow("fecha_hora"));
        n.leida = c.getInt(c.getColumnIndexOrThrow("leida")) == 1;
        n.idRemoto = c.getString(c.getColumnIndexOrThrow("id_remoto"));
        n.sincronizado = c.getInt(c.getColumnIndexOrThrow("sincronizado")) == 1;
        return n;
    }

    private ContactoConfianza mapearContacto(Cursor c) {
        ContactoConfianza con = new ContactoConfianza();
        con.idContacto = c.getLong(c.getColumnIndexOrThrow("id_contacto"));
        con.idUsuario = c.getLong(c.getColumnIndexOrThrow("id_usuario"));
        con.nombre = c.getString(c.getColumnIndexOrThrow("nombre"));
        con.telefono = c.getString(c.getColumnIndexOrThrow("telefono"));
        con.relacion = c.getString(c.getColumnIndexOrThrow("relacion"));
        con.idRemoto = c.getString(c.getColumnIndexOrThrow("id_remoto"));
        con.sincronizado = c.getInt(c.getColumnIndexOrThrow("sincronizado")) == 1;
        return con;
    }

    private <T> void publicar(CallbackResultado<T> callback, T valor) {
        if (callback != null) {
            hiloPrincipal.post(() -> callback.alCompletar(valor));
        }
    }
}
