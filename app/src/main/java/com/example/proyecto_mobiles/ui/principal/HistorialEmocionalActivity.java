package com.example.proyecto_mobiles.ui.principal;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.EvaluacionChecking;
import com.example.proyecto_mobiles.modelo.RegistroEmocional;
import com.example.proyecto_mobiles.ui.componentes.MenuCircularInferiorVista;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

import java.util.List;
import java.util.Locale;

public class HistorialEmocionalActivity extends AppCompatActivity {

    private static final String[] MESES = {
            "Todos", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    private LinearLayout contenedorRegistros;
    private TextView tvSelectorMes;
    private TextView tvSelectorTipo;
    private MenuCircularInferiorVista menuCircular;
    private RepositorioEmocional repositorio;

    private String filtroMesCodigo = "Todos";
    private boolean mostrarChecking = false; // false = Emociones (Quiz Fast), true = Respuestas de Checking

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizHistorial));
        NavegacionUtil.configurarEncabezado(this, "Historial", false);

        repositorio = RepositorioEmocional.obtenerInstancia(this);
        contenedorRegistros = findViewById(R.id.contenedorRegistrosHistorial);
        tvSelectorMes = findViewById(R.id.tvSelectorMesHistorial);
        tvSelectorTipo = findViewById(R.id.tvSelectorTipoHistorial);

        menuCircular = findViewById(R.id.menuCircularInferior);
        menuCircular.configurar(MenuCircularInferiorVista.PESTANA_HISTORIAL, true);
        menuCircular.establecerListenerEmocionRapida(registro -> {
            if (!mostrarChecking) cargarHistorial();
        });

        tvSelectorMes.setOnClickListener(v -> mostrarMenuMeses());
        tvSelectorTipo.setOnClickListener(v -> mostrarMenuTipo());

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
        cargarHistorial();
    }

    private void mostrarMenuMeses() {
        PopupMenu menu = new PopupMenu(this, tvSelectorMes);
        for (int i = 0; i < MESES.length; i++) {
            menu.getMenu().add(0, i, i, MESES[i]);
        }
        menu.setOnMenuItemClickListener(item -> {
            int idx = item.getItemId();
            if (idx == 0) {
                filtroMesCodigo = "Todos";
                tvSelectorMes.setText("Mes: Todos ▾");
            } else {
                filtroMesCodigo = String.format(Locale.US, "%02d", idx);
                tvSelectorMes.setText("Mes: " + MESES[idx] + " ▾");
            }
            cargarHistorial();
            return true;
        });
        menu.show();
    }

    private void mostrarMenuTipo() {
        PopupMenu menu = new PopupMenu(this, tvSelectorTipo);
        menu.getMenu().add(0, 1, 0, "Emociones");
        menu.getMenu().add(0, 2, 1, "Respuestas de Checking");
        menu.setOnMenuItemClickListener(item -> {
            mostrarChecking = (item.getItemId() == 2);
            tvSelectorTipo.setText(mostrarChecking ? "Checking ▾" : "Emociones ▾");
            cargarHistorial();
            return true;
        });
        menu.show();
    }

    // Alterna la consulta entre emociones rápidas y evaluaciones de Checking filtradas por mes
    private void cargarHistorial() {
        if (mostrarChecking) {
            repositorio.obtenerHistorialChecking(filtroMesCodigo, this::renderizarChecking);
        } else {
            repositorio.obtenerHistorialEmociones(filtroMesCodigo, this::renderizarEmociones);
        }
    }

    private void renderizarEmociones(List<RegistroEmocional> lista) {
        contenedorRegistros.removeAllViews();
        if (lista.isEmpty()) {
            agregarMensajeVacio("No hay emociones registradas con Emotional Quiz Fast en este periodo.");
            return;
        }
        for (RegistroEmocional reg : lista) {
            contenedorRegistros.addView(crearTarjetaEmocion(reg));
        }
    }

    private void renderizarChecking(List<EvaluacionChecking> lista) {
        contenedorRegistros.removeAllViews();
        if (lista.isEmpty()) {
            agregarMensajeVacio("No hay evaluaciones de Checking guardadas en este periodo.");
            return;
        }
        for (EvaluacionChecking eval : lista) {
            contenedorRegistros.addView(crearTarjetaChecking(eval));
        }
    }

    private View crearTarjetaEmocion(RegistroEmocional reg) {
        LinearLayout tarjeta = new LinearLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        tarjeta.setLayoutParams(lp);
        tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_blanca);
        tarjeta.setElevation(dp(2));
        tarjeta.setGravity(Gravity.CENTER_VERTICAL);
        tarjeta.setOrientation(LinearLayout.HORIZONTAL);
        tarjeta.setPadding(dp(14), dp(12), dp(16), dp(12));

        View barraColor = new View(this);
        LinearLayout.LayoutParams lpBarra = new LinearLayout.LayoutParams(dp(5), dp(42));
        lpBarra.setMarginEnd(dp(12));
        barraColor.setLayoutParams(lpBarra);
        GradientDrawable barraBg = new GradientDrawable();
        barraBg.setCornerRadius(dp(4));
        barraBg.setColor(EmocionesUtil.obtenerColor(reg.estadoEmocional));
        barraColor.setBackground(barraBg);

        ImageView ivIcono = new ImageView(this);
        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(38), dp(38));
        lpIcono.setMarginEnd(dp(12));
        ivIcono.setLayoutParams(lpIcono);
        ivIcono.setImageResource(EmocionesUtil.obtenerIconoRes(reg.estadoEmocional));

        LinearLayout textos = new LinearLayout(this);
        textos.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        textos.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitulo = new TextView(this);
        tvTitulo.setText(reg.estadoEmocional);
        tvTitulo.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
        tvTitulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        tvTitulo.setTypeface(null, Typeface.BOLD);

        TextView tvMeta = new TextView(this);
        tvMeta.setText("Emotional Quiz Fast · " + reg.fechaHora);
        tvMeta.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
        tvMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);

        textos.addView(tvTitulo);
        textos.addView(tvMeta);

        tarjeta.addView(barraColor);
        tarjeta.addView(ivIcono);
        tarjeta.addView(textos);

        tarjeta.setOnClickListener(v -> mostrarDetalleEmocion(reg));
        return tarjeta;
    }

    private View crearTarjetaChecking(EvaluacionChecking eval) {
        LinearLayout tarjeta = new LinearLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        tarjeta.setLayoutParams(lp);
        tarjeta.setBackgroundResource(R.drawable.bg_tarjeta_blanca);
        tarjeta.setElevation(dp(3));
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout filaSup = new LinearLayout(this);
        filaSup.setGravity(Gravity.CENTER_VERTICAL);
        filaSup.setOrientation(LinearLayout.HORIZONTAL);

        ImageView ivIcono = new ImageView(this);
        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(34), dp(34));
        lpIcono.setMarginEnd(dp(10));
        ivIcono.setLayoutParams(lpIcono);
        ivIcono.setImageResource(EmocionesUtil.obtenerIconoRes(eval.emocion));

        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        cabecera.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitulo = new TextView(this);
        tvTitulo.setText("Evaluación Checking · " + eval.emocion);
        tvTitulo.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
        tvTitulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tvTitulo.setTypeface(null, Typeface.BOLD);

        TextView tvFecha = new TextView(this);
        tvFecha.setText(eval.fechaHora);
        tvFecha.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
        tvFecha.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);

        cabecera.addView(tvTitulo);
        cabecera.addView(tvFecha);
        filaSup.addView(ivIcono);
        filaSup.addView(cabecera);

        TextView tvResumen = new TextView(this);
        tvResumen.setText(eval.resumenResultado);
        tvResumen.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
        tvResumen.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        tvResumen.setPadding(0, dp(8), 0, dp(4));

        TextView tvVerDetalle = new TextView(this);
        tvVerDetalle.setText("Toca para ver respuestas completas →");
        tvVerDetalle.setTextColor(getResources().getColor(R.color.azul_lavanda_oscuro, getTheme()));
        tvVerDetalle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tvVerDetalle.setTypeface(null, Typeface.BOLD);

        tarjeta.addView(filaSup);
        tarjeta.addView(tvResumen);
        tarjeta.addView(tvVerDetalle);

        tarjeta.setOnClickListener(v -> {
            Intent intent = new Intent(this, DetalleCheckingActivity.class);
            intent.putExtra(DetalleCheckingActivity.EXTRA_ID_EVALUACION, eval.idEvaluacion);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
        return tarjeta;
    }

    // Solo permite consultar y eliminar con confirmación, sin modificar registros pasados
    private void mostrarDetalleEmocion(RegistroEmocional reg) {
        String estadoSync = reg.sincronizado ? "Sincronizado en servidor" : "Guardado localmente (sincronización pendiente)";
        new AlertDialog.Builder(this)
                .setTitle("Registro emocional")
                .setMessage("Emoción: " + reg.estadoEmocional
                        + "\nOrigen: " + reg.origen
                        + "\nFecha y hora: " + reg.fechaHora
                        + "\nEstado: " + estadoSync)
                .setNegativeButton("Eliminar", (d, w) -> confirmarEliminacionEmocion(reg))
                .setPositiveButton("Cerrar", null)
                .show();
    }

    private void confirmarEliminacionEmocion(RegistroEmocional reg) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Deseas eliminar permanentemente este registro emocional? También se actualizarán tus estadísticas.")
                .setPositiveButton("Eliminar", (d, w) ->
                        repositorio.eliminarRegistroEmocional(reg, ok -> {
                            Toast.makeText(this, "Registro eliminado", Toast.LENGTH_SHORT).show();
                            cargarHistorial();
                        }))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void agregarMensajeVacio(String texto) {
        TextView vacio = new TextView(this);
        vacio.setText(texto);
        vacio.setGravity(Gravity.CENTER);
        vacio.setPadding(dp(12), dp(28), dp(12), dp(20));
        vacio.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
        vacio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        contenedorRegistros.addView(vacio);
    }

    private int dp(int valor) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, valor, getResources().getDisplayMetrics()));
    }
}
