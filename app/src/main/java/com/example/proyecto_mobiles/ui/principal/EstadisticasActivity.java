package com.example.proyecto_mobiles.ui.principal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.componentes.GraficaBarrasVista;
import com.example.proyecto_mobiles.ui.componentes.MenuCircularInferiorVista;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class EstadisticasActivity extends AppCompatActivity {

    private GraficaBarrasVista graficaEmociones;
    private GraficaBarrasVista graficaActividades;
    private TextView tvFiltro;
    private TextView tvTotalQuizFast;
    private TextView tvTotalCheckings;
    private TextView tvTotalEmociones;
    private TextView tvProgresoEjercicios;
    private TextView tvResumenRespiracion;
    private ProgressBar barraProgreso;
    private MenuCircularInferiorVista menuCircular;

    private String filtroActual = "Todos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizEstadisticas));
        NavegacionUtil.configurarEncabezado(this, "Estadísticas", false);

        graficaEmociones = findViewById(R.id.graficaEmociones);
        graficaActividades = findViewById(R.id.graficaActividades);
        tvFiltro = findViewById(R.id.tvTextoFiltroEstadisticas);
        tvTotalQuizFast = findViewById(R.id.tvTotalQuizFast);
        tvTotalCheckings = findViewById(R.id.tvTotalCheckings);
        tvTotalEmociones = findViewById(R.id.tvTotalEmocionesValidas);
        tvProgresoEjercicios = findViewById(R.id.tvProgresoEjercicios);
        tvResumenRespiracion = findViewById(R.id.tvResumenRespiracion);
        barraProgreso = findViewById(R.id.barraProgresoEjercicios);
        View btnFiltro = findViewById(R.id.btnFiltroEstadisticas);

        menuCircular = findViewById(R.id.menuCircularInferior);
        menuCircular.configurar(MenuCircularInferiorVista.PESTANA_ESTADISTICAS, true);
        menuCircular.establecerListenerEmocionRapida(reg -> recargarEstadisticas());

        // Filtra la gráfica emocional por origen: Todos, Emotional Quiz Fast o Checking
        btnFiltro.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, btnFiltro);
            popup.getMenu().add(0, 1, 0, "Todos");
            popup.getMenu().add(0, 2, 1, "Emotional Quiz Fast");
            popup.getMenu().add(0, 3, 2, "Checking");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 1) {
                    filtroActual = "Todos";
                    tvFiltro.setText("Todos");
                } else if (item.getItemId() == 2) {
                    filtroActual = "QuizFast";
                    tvFiltro.setText("Quiz Fast");
                } else {
                    filtroActual = "Checking";
                    tvFiltro.setText("Checking");
                }
                recargarEstadisticas();
                return true;
            });
            popup.show();
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (menuCircular.estaAbierto()) {
                    menuCircular.cerrarMenuActual(null);
                } else {
                    finish();
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        menuCircular.alReanudarPantalla();
        recargarEstadisticas();
    }

    // Consulta datos reales en SQLite para emociones (%) y actividades realizadas
    private void recargarEstadisticas() {
        RepositorioEmocional.obtenerInstancia(this).obtenerEstadisticasReales(filtroActual, est -> {
            graficaEmociones.configurarDatos(
                    est.porcentajesEmociones,
                    EmocionesUtil.TODAS,
                    EmocionesUtil.COLORES,
                    "Porcentaje (%)",
                    true,
                    "Sin registros emocionales aún"
            );

            tvTotalQuizFast.setText(String.valueOf(est.totalQuizFast));
            tvTotalCheckings.setText(String.valueOf(est.totalCheckings));
            tvTotalEmociones.setText(String.valueOf(est.totalRegistrosEmocionales));

            float[] valoresAct = new float[]{
                    est.totalRespiraciones,
                    est.totalEjercicios,
                    est.totalCheckings
            };
            String[] etiquetasAct = new String[]{"Respiración", "Ejercicios", "Checking"};
            int[] coloresAct = new int[]{
                    Color.parseColor("#82C09A"),
                    Color.parseColor("#96B2DB"),
                    Color.parseColor("#F5A683")
            };
            graficaActividades.configurarDatos(
                    valoresAct,
                    etiquetasAct,
                    coloresAct,
                    "Cantidad",
                    false,
                    "Aún no has completado actividades"
            );

            int totalAct = est.totalRespiraciones + est.totalEjercicios;
            tvProgresoEjercicios.setText("Progreso de actividades: " + est.progresoEjerciciosPct
                    + "% (" + totalAct + " realizadas)");
            barraProgreso.setProgress(est.progresoEjerciciosPct);
            tvResumenRespiracion.setText("Respiración acumulada: " + est.minutosRespiracion
                    + " min · Sesiones: " + est.totalRespiraciones
                    + " · Ejercicios: " + est.totalEjercicios);
        });
    }
}
