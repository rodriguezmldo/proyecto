package com.example.proyecto_mobiles.datos.remoto;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

public final class ClienteVolley {

    private static ClienteVolley instancia;
    private final RequestQueue colaPeticiones;

    private ClienteVolley(Context contexto) {
        // Usa el contexto de la aplicación para evitar fugas de memoria
        colaPeticiones = Volley.newRequestQueue(contexto.getApplicationContext());
    }

    // Singleton para compartir una sola cola HTTP en toda la app
    public static synchronized ClienteVolley obtenerInstancia(Context contexto) {
        if (instancia == null) {
            instancia = new ClienteVolley(contexto);
        }
        return instancia;
    }

    public <T> void agregarPeticion(Request<T> peticion) {
        colaPeticiones.add(peticion);
    }
}
