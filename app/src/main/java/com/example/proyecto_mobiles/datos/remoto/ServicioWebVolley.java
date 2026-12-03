package com.example.proyecto_mobiles.datos.remoto;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.example.proyecto_mobiles.modelo.ConsejoDiario;
import com.example.proyecto_mobiles.ui.util.FechasCalendarioUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServicioWebVolley {

    private static final String TAG = "VOLLEY_HTTP";
    public static final String URL_BASE = "https://jsonplaceholder.typicode.com/posts";
    private static final int TIEMPO_ESPERA_MS = 7000;

    private static final String[] TITULOS_BIENESTAR = {
            "Respira antes de estudiar",
            "Organiza tus entregas",
            "Cuida tu descanso",
            "Pausa de atención plena",
            "Pide apoyo a tiempo"
    };

    private static final String[] TEXTOS_BIENESTAR = {
            "Antes de abrir tus apuntes, realiza tres ciclos lentos de inhalación y exhalación.",
            "Enfócate en una sola asignatura durante 25 minutos y descansa 5 minutos al terminar.",
            "Dormir al menos 7 horas mejora tu concentración y regula la respuesta al estrés.",
            "Si sientes saturación en exámenes, identifica 5 elementos a tu alrededor para volver al presente.",
            "Compartir cómo te sientes con un amigo, familiar o tutor aligera la carga emocional."
    };

    public interface CallbackConsejos {
        void alObtenerConsejos(List<ConsejoDiario> consejos);
        void alOcurrirError(String mensajeError);
    }

    public interface CallbackOperacion {
        void alCompletar(String idRemoto);
        void alOcurrirError(String mensajeError);
    }

    private final Context contexto;
    private final ClienteVolley cliente;

    public ServicioWebVolley(Context contexto) {
        this.contexto = contexto.getApplicationContext();
        this.cliente = ClienteVolley.obtenerInstancia(this.contexto);
    }

    public boolean hayConexionInternet() {
        ConnectivityManager cm = (ConnectivityManager) contexto.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    // GET: descarga consejos de bienestar en JSON
    public void obtenerConsejosRemotos(CallbackConsejos callback) {
        String url = URL_BASE + "?_limit=5";
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                respuesta -> {
                    if (respuesta == null || respuesta.length() == 0) {
                        Log.w(TAG, "GET " + url + " -> respuesta vacía");
                        callback.alOcurrirError("El servicio web devolvió una respuesta vacía.");
                        return;
                    }
                    Log.d(TAG, "GET " + url + " -> OK (" + respuesta.length() + " elementos)");
                    List<ConsejoDiario> lista = new ArrayList<>();
                    String ahora = FechasCalendarioUtil.fechaHoraActualLocal();
                    for (int i = 0; i < respuesta.length(); i++) {
                        try {
                            JSONObject obj = respuesta.getJSONObject(i);
                            int idApi = obj.optInt("id", i + 1);
                            ConsejoDiario consejo = new ConsejoDiario();
                            consejo.idRemoto = "remoto_consejo_" + idApi;
                            consejo.titulo = TITULOS_BIENESTAR[i % TITULOS_BIENESTAR.length];
                            consejo.contenido = TEXTOS_BIENESTAR[i % TEXTOS_BIENESTAR.length];
                            consejo.categoria = "Bienestar Estudiantil";
                            consejo.fechaActualizacion = ahora;
                            lista.add(consejo);
                        } catch (JSONException ignored) {
                        }
                    }
                    callback.alObtenerConsejos(lista);
                },
                error -> {
                    String msg = traducirErrorVolley(error);
                    Log.w(TAG, "GET " + url + " -> ERROR: " + msg);
                    callback.alOcurrirError(msg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return cabecerasJson();
            }

            @Override
            protected Response<JSONArray> parseNetworkResponse(NetworkResponse response) {
                if (response.statusCode < 200 || response.statusCode >= 300) {
                    return Response.error(new ServerError(response));
                }
                return super.parseNetworkResponse(response);
            }
        };
        aplicarPolitica(peticion);
        cliente.agregarPeticion(peticion);
    }

    // POST: envía nuevos registros locales al servicio REST
    public void enviarEntidadRemota(String prefijoTipo, String titulo, String detalle,
                                    long idUsuario, long idLocal, CallbackOperacion callback) {
        JSONObject cuerpo = new JSONObject();
        try {
            cuerpo.put("tipo", prefijoTipo);
            cuerpo.put("title", titulo != null ? titulo : prefijoTipo);
            cuerpo.put("body", detalle != null ? detalle : "");
            cuerpo.put("userId", Math.max(1, idUsuario));
            cuerpo.put("idLocal", idLocal);
        } catch (JSONException ignored) {
        }

        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.POST,
                URL_BASE,
                cuerpo,
                respuesta -> {
                    if (respuesta == null || respuesta.length() == 0) {
                        callback.alOcurrirError("El servidor devolvió una respuesta vacía.");
                        return;
                    }
                    int idServidor = respuesta.optInt("id", 101);
                    String idAsignado = prefijoTipo + "_" + idServidor + "_" + idLocal;
                    Log.d(TAG, "POST " + URL_BASE + " [" + prefijoTipo + "] -> OK (idRemoto=" + idAsignado + ")");
                    callback.alCompletar(idAsignado);
                },
                error -> {
                    String msg = traducirErrorVolley(error);
                    Log.w(TAG, "POST " + URL_BASE + " [" + prefijoTipo + "] -> ERROR: " + msg);
                    callback.alOcurrirError(msg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return cabecerasJson();
            }

            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                if (response.statusCode < 200 || response.statusCode >= 300) {
                    return Response.error(new ServerError(response));
                }
                return super.parseNetworkResponse(response);
            }
        };
        aplicarPolitica(peticion);
        cliente.agregarPeticion(peticion);
    }

    // PUT: actualiza perfil o contactos en el servicio REST
    public void actualizarEntidadRemota(String idRemoto, String titulo, String detalle,
                                        long idUsuario, CallbackOperacion callback) {
        int idRecurso = extraerIdNumericoRecurso(idRemoto);
        String url = URL_BASE + "/" + idRecurso;
        JSONObject cuerpo = new JSONObject();
        try {
            cuerpo.put("id", idRecurso);
            cuerpo.put("title", titulo != null ? titulo : "");
            cuerpo.put("body", detalle != null ? detalle : "");
            cuerpo.put("userId", Math.max(1, idUsuario));
        } catch (JSONException ignored) {
        }

        JsonObjectRequest peticion = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                cuerpo,
                respuesta -> {
                    Log.d(TAG, "PUT " + url + " -> OK");
                    callback.alCompletar(idRemoto != null ? idRemoto : "rem_put_" + idRecurso);
                },
                error -> {
                    String msg = traducirErrorVolley(error);
                    Log.w(TAG, "PUT " + url + " -> ERROR: " + msg);
                    callback.alOcurrirError(msg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return cabecerasJson();
            }

            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                if (response.statusCode < 200 || response.statusCode >= 300) {
                    return Response.error(new ServerError(response));
                }
                return super.parseNetworkResponse(response);
            }
        };
        aplicarPolitica(peticion);
        cliente.agregarPeticion(peticion);
    }

    // DELETE: notifica eliminaciones de registros sincronizados
    public void eliminarRecursoRemoto(String idRemoto, CallbackOperacion callback) {
        int idRecurso = extraerIdNumericoRecurso(idRemoto);
        String url = URL_BASE + "/" + idRecurso;
        StringRequest peticion = new StringRequest(
                Request.Method.DELETE,
                url,
                respuesta -> {
                    Log.d(TAG, "DELETE " + url + " -> OK");
                    callback.alCompletar(idRemoto);
                },
                error -> {
                    String msg = traducirErrorVolley(error);
                    Log.w(TAG, "DELETE " + url + " -> ERROR: " + msg);
                    callback.alOcurrirError(msg);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return cabecerasJson();
            }
        };
        aplicarPolitica(peticion);
        cliente.agregarPeticion(peticion);
    }

    private int extraerIdNumericoRecurso(String idRemoto) {
        if (idRemoto != null) {
            String[] partes = idRemoto.split("_");
            for (String p : partes) {
                try {
                    int n = Integer.parseInt(p);
                    if (n >= 1 && n <= 100) return n;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return 1;
    }

    private Map<String, String> cabecerasJson() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json; charset=utf-8");
        return headers;
    }

    private void aplicarPolitica(Request<?> peticion) {
        peticion.setRetryPolicy(new DefaultRetryPolicy(
                TIEMPO_ESPERA_MS, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
    }

    private String traducirErrorVolley(VolleyError error) {
        if (error instanceof NoConnectionError || error instanceof NetworkError) {
            return "Sin conexión a internet. Cambios guardados localmente.";
        }
        if (error instanceof TimeoutError) {
            return "Tiempo de espera agotado al contactar el servidor.";
        }
        if (error instanceof ParseError) {
            return "Respuesta JSON inválida o mal formada del servidor.";
        }
        if (error instanceof ServerError && error.networkResponse != null) {
            return "Error del servidor (HTTP " + error.networkResponse.statusCode + ").";
        }
        return "Sincronización pendiente; se reintentará automáticamente.";
    }
}
