package com.example.proyecto_mobiles.ui.ayuda;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class EjerciciosActivity extends AppCompatActivity {





    private static final String[] TITULOS = {
            "Técnica 5-4-3-2-1",
            "Relajación Muscular",
            "Pausa de Estudio 25/5",
            "Descarga Escrita",
            "Estiramiento Cervical",
            "Reenfoque en Exámenes"
    };

    private static final String[] DESCRIPCIONES = {
            "Identifica 5 cosas que ves, 4 que puedes tocar, 3 sonidos, 2 aromas y realiza 1 respiración profunda para volver al presente.",
            "Eleva tus hombros suavemente durante 4 segundos, mantén la tensión y suelta despacio al exhalar para liberar rigidez acumulada.",
            "Cierra tus apuntes por 5 minutos, aléjate de la pantalla, hidrátate y camina un poco antes del siguiente bloque de estudio.",
            "Escribe en una línea la preocupación principal del día y define una acción concreta y pequeña que puedas resolver hoy.",
            "Inclina suavemente la cabeza hacia cada hombro durante 10 segundos manteniendo la espalda recta y la mandíbula relajada.",
            "Antes de responder un examen, lee las instrucciones con calma, empieza por la pregunta que dominas y regula tu respiración."
    };

    private int indice = 0;
    private View tarjeta;
    private TextView tvPaso;
    private TextView tvTitulo;
    private TextView tvDescripcion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercises);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizEjercicios));
        NavegacionUtil.configurarEncabezado(this, "Ejercicios", true);

        tarjeta = findViewById(R.id.tarjetaEjercicio);
        tvPaso = findViewById(R.id.tvPasoEjercicio);
        tvTitulo = findViewById(R.id.tvTituloEjercicio);
        tvDescripcion = findViewById(R.id.tvDescripcionEjercicio);

        mostrarActividad(false);

        // Navegación circular entre las actividades de bienestar
        findViewById(R.id.btnEjercicioAnterior).setOnClickListener(v -> {
            indice = (indice - 1 + TITULOS.length) % TITULOS.length;
            mostrarActividad(true);
        });

        findViewById(R.id.btnEjercicioSiguiente).setOnClickListener(v -> {
            indice = (indice + 1) % TITULOS.length;
            mostrarActividad(true);
        });

        // Guarda el ejercicio completado en SQLite para reflejarlo en estadísticas y calendario
        findViewById(R.id.btnCompletarEjercicio).setOnClickListener(v ->
                RepositorioEmocional.obtenerInstancia(this).registrarActividad(
                        "Ejercicio",
                        TITULOS[indice],
                        180,
                        id -> Toast.makeText(this,
                                "Ejercicio '" + TITULOS[indice] + "' registrado en tu progreso",
                                Toast.LENGTH_SHORT).show()
                )
        );
    }

    private void mostrarActividad(boolean animar) {
        if (animar) {
            tarjeta.setAlpha(0.5f);
            tarjeta.animate().alpha(1f).setDuration(180).start();
        }
        tvPaso.setText("Actividad " + (indice + 1) + " / " + TITULOS.length);
        tvTitulo.setText(TITULOS[indice]);
        tvDescripcion.setText(DESCRIPCIONES[indice]);
    }
}
