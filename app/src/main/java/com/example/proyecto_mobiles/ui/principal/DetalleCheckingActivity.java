package com.example.proyecto_mobiles.ui.principal;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.EvaluacionChecking;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

import org.json.JSONArray;
import org.json.JSONObject;

public class DetalleCheckingActivity extends AppCompatActivity {

    public static final String EXTRA_ID_EVALUACION = "extra_id_evaluacion";

    private EvaluacionChecking evaluacionActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_checking);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizDetalleChecking));
        NavegacionUtil.configurarEncabezado(this, "Detalle de Checking", true);

        long idEvaluacion = getIntent().getLongExtra(EXTRA_ID_EVALUACION, -1L);
        if (idEvaluacion <= 0) {
            finish();
            return;
        }

        RepositorioEmocional repo = RepositorioEmocional.obtenerInstancia(this);
        repo.obtenerCheckingPorId(idEvaluacion, eval -> {
            if (eval == null) {
                finish();
                return;
            }
            evaluacionActual = eval;
            renderizarEvaluacion(eval);
        });

        // Permite eliminar la evaluación con confirmación y recalcula estadísticas automáticamente
        findViewById(R.id.btnEliminarDetalleChecking).setOnClickListener(v -> {
            if (evaluacionActual == null) return;
            new AlertDialog.Builder(this)
                    .setTitle("Confirmar eliminación")
                    .setMessage("¿Deseas eliminar permanentemente esta evaluación de Checking? También se actualizarán tus estadísticas.")
                    .setPositiveButton("Eliminar", (d, w) ->
                            repo.eliminarEvaluacionChecking(evaluacionActual, ok -> {
                                Toast.makeText(this, "Evaluación eliminada", Toast.LENGTH_SHORT).show();
                                finish();
                            }))
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void renderizarEvaluacion(EvaluacionChecking eval) {
        ImageView ivEmocion = findViewById(R.id.ivDetalleEmocion);
        TextView tvEmocion = findViewById(R.id.tvDetalleEmocionNombre);
        TextView tvFecha = findViewById(R.id.tvDetalleFecha);
        TextView tvResumen = findViewById(R.id.tvDetalleResumen);

        ivEmocion.setImageResource(EmocionesUtil.obtenerIconoRes(eval.emocion));
        tvEmocion.setText("Emoción: " + eval.emocion);
        tvFecha.setText(eval.fechaHora);
        tvResumen.setText(eval.resumenResultado);

        poblarRespuestas(findViewById(R.id.contenedorDetalleMultiples), eval.respuestasMultiplesJson);
        poblarRespuestas(findViewById(R.id.contenedorDetalleAbiertas), eval.respuestasAbiertasJson);
    }

    // Convierte el JSON guardado en SQLite en tarjetas de solo lectura
    private void poblarRespuestas(LinearLayout contenedor, String json) {
        contenedor.removeAllViews();
        try {
            JSONArray arreglo = new JSONArray(json);
            for (int i = 0; i < arreglo.length(); i++) {
                JSONObject item = arreglo.getJSONObject(i);
                LinearLayout card = new LinearLayout(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.topMargin = dp(8);
                card.setLayoutParams(lp);
                card.setBackgroundResource(R.drawable.bg_tarjeta_blanca);
                card.setElevation(dp(2));
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(14), dp(12), dp(14), dp(12));

                TextView tvP = new TextView(this);
                tvP.setText(item.optString("pregunta", "Pregunta"));
                tvP.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
                tvP.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tvP.setTypeface(null, Typeface.BOLD);

                TextView tvR = new TextView(this);
                tvR.setText(item.optString("respuesta", ""));
                tvR.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
                tvR.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                tvR.setPadding(0, dp(4), 0, 0);

                card.addView(tvP);
                card.addView(tvR);
                contenedor.addView(card);
            }
        } catch (Exception ignored) {
        }
    }

    private int dp(int valor) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, valor, getResources().getDisplayMetrics()));
    }
}
