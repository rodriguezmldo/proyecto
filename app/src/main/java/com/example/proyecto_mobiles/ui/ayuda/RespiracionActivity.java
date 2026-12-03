package com.example.proyecto_mobiles.ui.ayuda;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.componentes.RelojRespiracionVista;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;






public class RespiracionActivity extends AppCompatActivity {

    private final Handler manejador = new Handler(Looper.getMainLooper());
    private RelojRespiracionVista relojVista;
    private TextView tvFase;
    private TextView tvInstruccion;
    private TextView tvVelocidad;

    private boolean activo = true;
    private long duracionCicloMs = 12000L;
    private long tiempoCicloMs = 0L;
    private long tiempoAcumuladoMs = 0L;
    private long ultimoTick = 0L;
    private String etiquetaVelocidad = "Moderada";

    // Bucle de animación que divide cada ciclo en 3 fases: inhalar, mantener y exhalar
    private final Runnable cicloRespiracion = new Runnable() {
        @Override
        public void run() {
            if (!activo) return;
            long ahora = System.currentTimeMillis();
            if (ultimoTick > 0) {
                long delta = ahora - ultimoTick;
                tiempoCicloMs = (tiempoCicloMs + delta) % duracionCicloMs;
                tiempoAcumuladoMs += delta;
            }
            ultimoTick = ahora;

            float fraccion = (float) tiempoCicloMs / (float) duracionCicloMs;
            float angulo = fraccion * 360f;
            float expansion;

            if (fraccion < 0.333f) {
                expansion = fraccion / 0.333f;
                tvFase.setText("Fase: Inhalar");
                tvInstruccion.setText("Inhala suavemente por la nariz...");
            } else if (fraccion < 0.666f) {
                expansion = 1f;
                tvFase.setText("Fase: Mantener");
                tvInstruccion.setText("Sostén el aire con calma...");
            } else {
                expansion = 1f - ((fraccion - 0.666f) / 0.334f);
                tvFase.setText("Fase: Exhalar");
                tvInstruccion.setText("Exhala despacio liberando la tensión...");
            }

            relojVista.actualizarProgreso(angulo, expansion);
            manejador.postDelayed(this, 32L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizRespiracion));
        NavegacionUtil.configurarEncabezado(this, "Respiración", true);

        relojVista = findViewById(R.id.relojRespiracion);
        tvFase = findViewById(R.id.tvFaseRespiracion);
        tvInstruccion = findViewById(R.id.tvInstruccionRespiracion);
        tvVelocidad = findViewById(R.id.tvEtiquetaVelocidad);
        SeekBar barraVelocidad = findViewById(R.id.barraVelocidadRespiracion);

        relojVista.setOnClickListener(v -> {
            activo = !activo;
            if (activo) {
                ultimoTick = System.currentTimeMillis();
                manejador.post(cicloRespiracion);
            } else {
                manejador.removeCallbacks(cicloRespiracion);
                tvFase.setText("Fase de Respiración (Pausa)");
                tvInstruccion.setText("Toca el círculo para continuar");
            }
        });

        barraVelocidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                duracionCicloMs = 15000L - (progress * 75L);
                if (progress < 30) {
                    etiquetaVelocidad = "Pausada";
                } else if (progress < 70) {
                    etiquetaVelocidad = "Moderada";
                } else {
                    etiquetaVelocidad = "Fluida";
                }
                tvVelocidad.setText("Velocidad (" + etiquetaVelocidad + ")");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        findViewById(R.id.tvAyudaRapidaRespiracion).setOnClickListener(v -> {
            startActivity(new Intent(this, TelefonosAyudaActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (activo) {
            ultimoTick = System.currentTimeMillis();
            manejador.removeCallbacks(cicloRespiracion);
            manejador.post(cicloRespiracion);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        manejador.removeCallbacks(cicloRespiracion);
        // Guarda la sesión en SQLite solo si el usuario practicó al menos 5 segundos
        int segundos = (int) (tiempoAcumuladoMs / 1000L);
        if (segundos >= 5) {
            RepositorioEmocional.obtenerInstancia(this).registrarActividad(
                    "Respiración", "Respiración guiada (" + etiquetaVelocidad + ")", segundos, null);
            tiempoAcumuladoMs = 0L;
        }
    }
}
