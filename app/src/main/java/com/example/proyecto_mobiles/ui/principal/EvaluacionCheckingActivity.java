package com.example.proyecto_mobiles.ui.principal;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.ayuda.RespiracionActivity;
import com.example.proyecto_mobiles.ui.componentes.MenuCircularInferiorVista;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class EvaluacionCheckingActivity extends AppCompatActivity {

    private static final String[] PREGUNTAS_MULTIPLES = {
            "1. ¿Cómo percibes tu carga académica esta semana?",
            "2. ¿Qué nivel de tensión física o ansiedad has sentido hoy?",
            "3. ¿Cómo ha sido tu descanso y calidad de sueño?",
            "4. ¿Qué tan fácil te ha resultado concentrarte en tus actividades?",
            "5. ¿Qué recurso o apoyo te ayudaría más en este momento?"
    };

    private static final String[][] OPCIONES_MULTIPLES = {
            {"a) Ligera", "b) Manejable", "c) Exigente", "d) Abrumadora"},
            {"a) Ninguno", "b) Leve", "c) Moderado", "d) Alto"},
            {"a) Muy bueno", "b) Suficiente", "c) Irregular", "d) Insuficiente"},
            {"a) Muy fácil", "b) Con pausas", "c) Difícil", "d) Muy difícil"},
            {"a) Respiración", "b) Organizarme", "c) Pausa breve", "d) Hablar con alguien"}
    };

    private static final String[] PREGUNTAS_ABIERTAS = {
            "1. ¿Qué situación académica o personal influye más en cómo te sientes hoy?",
            "2. ¿Qué pensamientos te generan mayor presión o preocupación actualmente?",
            "3. ¿Cómo notas el estrés o la ansiedad en tu cuerpo o estado de ánimo?",
            "4. ¿Qué acción pequeña y realista te ayudaría a sentir mayor calma hoy?",
            "5. Escribe un recordatorio o mensaje de apoyo para ti mismo:"
    };

    private View[] botonesEmocion;
    private TextView tvEmocionSeleccionada;
    private MenuCircularInferiorVista menuCircular;

    private String emocionSeleccionada = EmocionesUtil.ALEGRIA;
    private final String[] respuestasMultiples = new String[PREGUNTAS_MULTIPLES.length];
    private final int[] puntajesMultiples = new int[PREGUNTAS_MULTIPLES.length];
    private final EditText[] camposAbiertos = new EditText[PREGUNTAS_ABIERTAS.length];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checking);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizChecking));
        NavegacionUtil.configurarEncabezado(this, "Checking", false);

        menuCircular = findViewById(R.id.menuCircularInferior);
        menuCircular.configurar(MenuCircularInferiorVista.PESTANA_NINGUNA, true);

        tvEmocionSeleccionada = findViewById(R.id.tvEmocionSeleccionadaChecking);
        botonesEmocion = new View[]{
                findViewById(R.id.chkEmocionAlegria),
                findViewById(R.id.chkEmocionTristeza),
                findViewById(R.id.chkEmocionEnojo),
                findViewById(R.id.chkEmocionAburrimiento),
                findViewById(R.id.chkEmocionAnsiedad)
        };

        for (int i = 0; i < botonesEmocion.length; i++) {
            final int idx = i;
            botonesEmocion[i].setOnClickListener(v -> seleccionarEmocion(idx));
        }
        seleccionarEmocion(0);

        construirPreguntasMultiples();
        construirPreguntasAbiertas();

        Button btnEnviar = findViewById(R.id.btnEnviarChecking);
        btnEnviar.setOnClickListener(v -> guardarChecking());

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
    }

    // Resalta la emoción elegida y difumina las demás
    private void seleccionarEmocion(int indice) {
        emocionSeleccionada = EmocionesUtil.TODAS[indice];
        tvEmocionSeleccionada.setText("Emoción seleccionada: " + emocionSeleccionada);
        for (int i = 0; i < botonesEmocion.length; i++) {
            boolean activo = (i == indice);
            botonesEmocion[i].animate()
                    .scaleX(activo ? 1.24f : 0.90f)
                    .scaleY(activo ? 1.24f : 0.90f)
                    .alpha(activo ? 1.0f : 0.45f)
                    .setDuration(160)
                    .start();
        }
    }

    private void construirPreguntasMultiples() {
        LinearLayout contenedor = findViewById(R.id.contenedorPreguntasMultiples);
        contenedor.removeAllViews();

        for (int i = 0; i < PREGUNTAS_MULTIPLES.length; i++) {
            final int idxPregunta = i;
            respuestasMultiples[i] = OPCIONES_MULTIPLES[i][1];
            puntajesMultiples[i] = 1;

            LinearLayout tarjeta = new LinearLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(10);
            tarjeta.setLayoutParams(lp);
            tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_blanca);
            tarjeta.setElevation(dp(2));
            tarjeta.setOrientation(LinearLayout.VERTICAL);
            tarjeta.setPadding(dp(14), dp(14), dp(14), dp(12));

            TextView tvTitulo = new TextView(this);
            tvTitulo.setText(PREGUNTAS_MULTIPLES[i]);
            tvTitulo.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
            tvTitulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tvTitulo.setTypeface(null, Typeface.BOLD);
            tarjeta.addView(tvTitulo);

            TextView[] vistasOpciones = new TextView[4];
            for (int fila = 0; fila < 2; fila++) {
                LinearLayout row = new LinearLayout(this);
                LinearLayout.LayoutParams lpRow = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lpRow.topMargin = dp(6);
                row.setLayoutParams(lpRow);
                row.setOrientation(LinearLayout.HORIZONTAL);

                for (int col = 0; col < 2; col++) {
                    int optIdx = fila * 2 + col;
                    TextView tvOpt = new TextView(this);
                    LinearLayout.LayoutParams lpOpt = new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    if (col == 0) lpOpt.setMarginEnd(dp(6));
                    tvOpt.setLayoutParams(lpOpt);
                    tvOpt.setPadding(dp(8), dp(7), dp(8), dp(7));
                    tvOpt.setText(OPCIONES_MULTIPLES[i][optIdx]);
                    tvOpt.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
                    tvOpt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    vistasOpciones[optIdx] = tvOpt;
                    row.addView(tvOpt);
                }
                tarjeta.addView(row);
            }

            for (int o = 0; o < 4; o++) {
                final int idxOpt = o;
                vistasOpciones[o].setOnClickListener(v -> {
                    respuestasMultiples[idxPregunta] = OPCIONES_MULTIPLES[idxPregunta][idxOpt];
                    puntajesMultiples[idxPregunta] = idxOpt;
                    actualizarEstiloOpciones(vistasOpciones, idxOpt);
                });
            }
            actualizarEstiloOpciones(vistasOpciones, 1);
            contenedor.addView(tarjeta);
        }
    }

    private void actualizarEstiloOpciones(TextView[] opciones, int indiceActivo) {
        for (int i = 0; i < opciones.length; i++) {
            boolean activo = (i == indiceActivo);
            opciones[i].setTextColor(activo ? Color.parseColor("#356C4D") : Color.parseColor("#22303F"));
            opciones[i].setTypeface(null, activo ? Typeface.BOLD : Typeface.NORMAL);
            opciones[i].setBackgroundResource(activo ? R.drawable.bg_campo_elevado : 0);
        }
    }

    private void construirPreguntasAbiertas() {
        LinearLayout contenedor = findViewById(R.id.contenedorPreguntasAbiertas);
        contenedor.removeAllViews();

        for (int i = 0; i < PREGUNTAS_ABIERTAS.length; i++) {
            LinearLayout tarjeta = new LinearLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(10);
            tarjeta.setLayoutParams(lp);
            tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_blanca);
            tarjeta.setElevation(dp(2));
            tarjeta.setOrientation(LinearLayout.VERTICAL);
            tarjeta.setPadding(dp(14), dp(14), dp(14), dp(12));

            TextView tvPregunta = new TextView(this);
            tvPregunta.setText(PREGUNTAS_ABIERTAS[i]);
            tvPregunta.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
            tvPregunta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            tvPregunta.setTypeface(null, Typeface.BOLD);
            tarjeta.addView(tvPregunta);

            EditText etResp = new EditText(this);
            LinearLayout.LayoutParams lpEt = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lpEt.topMargin = dp(8);
            etResp.setLayoutParams(lpEt);
            etResp.setMinLines(2);
            etResp.setGravity(Gravity.TOP | Gravity.START);
            etResp.setBackgroundResource(R.drawable.bg_campo_elevado);
            etResp.setPadding(dp(12), dp(10), dp(12), dp(10));
            etResp.setHint("Escribe tu respuesta aquí...");
            etResp.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            etResp.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
            etResp.setHintTextColor(getResources().getColor(R.color.texto_sugerencia, getTheme()));
            etResp.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);

            camposAbiertos[i] = etResp;
            tarjeta.addView(etResp);
            contenedor.addView(tarjeta);
        }
    }

    private void guardarChecking() {
        JSONArray arrMultiples = new JSONArray();
        JSONArray arrAbiertas = new JSONArray();
        int sumaTension = 0;

        try {
            for (int i = 0; i < PREGUNTAS_MULTIPLES.length; i++) {
                JSONObject obj = new JSONObject();
                obj.put("pregunta", PREGUNTAS_MULTIPLES[i]);
                obj.put("respuesta", respuestasMultiples[i]);
                arrMultiples.put(obj);
                if (i < 4) sumaTension += puntajesMultiples[i];
            }
            for (int i = 0; i < PREGUNTAS_ABIERTAS.length; i++) {
                String texto = camposAbiertos[i].getText().toString().trim();
                JSONObject obj = new JSONObject();
                obj.put("pregunta", PREGUNTAS_ABIERTAS[i]);
                obj.put("respuesta", texto.isEmpty() ? "Sin comentario registrado" : texto);
                arrAbiertas.put(obj);
            }
        } catch (JSONException ignored) {
        }

        String resumen;
        if (sumaTension >= 9 || EmocionesUtil.ANSIEDAD.equals(emocionSeleccionada)) {
            resumen = "Nivel de tensión elevado · Se sugiere pausa de respiración guiada.";
        } else if (sumaTension >= 5) {
            resumen = "Carga académica moderada · Mantén pausas cortas de descanso.";
        } else {
            resumen = "Estado equilibrado · Buen manejo de tu jornada estudiantil.";
        }

        RepositorioEmocional.obtenerInstancia(this).guardarEvaluacionChecking(
                emocionSeleccionada,
                resumen,
                arrMultiples.toString(),
                arrAbiertas.toString(),
                id -> {
                    for (EditText et : camposAbiertos) et.setText("");
                    Toast.makeText(this, "Checking guardado en historial y estadísticas", Toast.LENGTH_SHORT).show();
                    new AlertDialog.Builder(this)
                            .setTitle("Evaluación completada")
                            .setMessage("Emoción: " + emocionSeleccionada + "\n\n" + resumen)
                            .setPositiveButton("Ir a Respiración", (d, w) -> {
                                startActivity(new Intent(this, RespiracionActivity.class));
                                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                            })
                            .setNegativeButton("Continuar", null)
                            .show();
                }
        );
    }

    private int dp(int valor) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, valor, getResources().getDisplayMetrics()));
    }
}
