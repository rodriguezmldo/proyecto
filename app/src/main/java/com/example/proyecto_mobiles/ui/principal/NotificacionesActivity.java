package com.example.proyecto_mobiles.ui.principal;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.NotificacionApp;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

import java.util.List;

public class NotificacionesActivity extends AppCompatActivity {

    private LinearLayout contenedor;
    private TextView tvContador;
    private RepositorioEmocional repositorio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notificaciones);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizNotificaciones));
        NavegacionUtil.configurarEncabezado(this, "Notificaciones", true);

        repositorio = RepositorioEmocional.obtenerInstancia(this);
        contenedor = findViewById(R.id.contenedorNotificaciones);
        tvContador = findViewById(R.id.tvContadorNoLeidas);

        findViewById(R.id.btnMarcarTodasLeidas).setOnClickListener(v ->
                repositorio.marcarTodasNotificacionesLeidas(ok -> cargarNotificaciones()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarNotificaciones();
    }

    private void cargarNotificaciones() {
        repositorio.obtenerNotificaciones(this::renderizarLista);
    }

    private void renderizarLista(List<NotificacionApp> lista) {
        contenedor.removeAllViews();
        int noLeidas = 0;
        for (NotificacionApp n : lista) {
            if (!n.leida) noLeidas++;
        }
        tvContador.setText(noLeidas > 0
                ? noLeidas + " notificación(es) pendiente(s) de leer"
                : "Todas las notificaciones al día");

        if (lista.isEmpty()) {
            TextView vacio = new TextView(this);
            vacio.setText("Todavía no tienes notificaciones.\nAquí aparecerán recordatorios de eventos, respiración, perfil y bienestar.");
            vacio.setGravity(Gravity.CENTER);
            vacio.setPadding(dp(16), dp(40), dp(16), dp(20));
            vacio.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
            vacio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            contenedor.addView(vacio);
            return;
        }

        for (NotificacionApp notif : lista) {
            contenedor.addView(crearFilaNotificacion(notif));
        }
    }

    private View crearFilaNotificacion(NotificacionApp notif) {
        LinearLayout fila = new LinearLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        fila.setLayoutParams(lp);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(dp(14), dp(12), dp(14), dp(12));
        fila.setElevation(dp(2));

        GradientDrawable fondo = new GradientDrawable();
        fondo.setCornerRadius(dp(16));
        fondo.setColor(getResources().getColor(
                notif.leida ? R.color.superficie_blanca : R.color.fondo_no_leida, getTheme()));
        fondo.setStroke(dp(1), getResources().getColor(R.color.borde_sutil, getTheme()));
        fila.setBackground(fondo);

        ImageView icono = new ImageView(this);
        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(40), dp(40));
        lpIcono.setMarginEnd(dp(12));
        icono.setLayoutParams(lpIcono);
        icono.setPadding(dp(9), dp(9), dp(9), dp(9));
        icono.setImageResource(R.drawable.ic_notificacion);
        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(obtenerColorTipo(notif.tipo));
        icono.setBackground(circulo);

        LinearLayout textos = new LinearLayout(this);
        textos.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        textos.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitulo = new TextView(this);
        tvTitulo.setText(notif.titulo);
        tvTitulo.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
        tvTitulo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tvTitulo.setTypeface(null, notif.leida ? Typeface.NORMAL : Typeface.BOLD);

        TextView tvMensaje = new TextView(this);
        tvMensaje.setText(notif.mensaje);
        tvMensaje.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
        tvMensaje.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tvMensaje.setPadding(0, dp(2), 0, dp(3));

        TextView tvFecha = new TextView(this);
        tvFecha.setText(notif.tipo + " · " + notif.fechaHora);
        tvFecha.setTextColor(getResources().getColor(R.color.texto_sugerencia, getTheme()));
        tvFecha.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);

        textos.addView(tvTitulo);
        textos.addView(tvMensaje);
        textos.addView(tvFecha);

        fila.addView(icono);
        fila.addView(textos);

        // Punto distintivo para notificaciones no leídas
        if (!notif.leida) {
            View punto = new View(this);
            LinearLayout.LayoutParams lpPunto = new LinearLayout.LayoutParams(dp(10), dp(10));
            lpPunto.setMarginStart(dp(8));
            punto.setLayoutParams(lpPunto);
            punto.setBackgroundResource(R.drawable.bg_punto_rojo);
            fila.addView(punto);
        }

        fila.setOnClickListener(v -> {
            if (!notif.leida) {
                repositorio.marcarNotificacionLeida(notif.idNotificacion, ok -> cargarNotificaciones());
            }
            new AlertDialog.Builder(this)
                    .setTitle(notif.titulo)
                    .setMessage(notif.mensaje + "\n\nRecibida: " + notif.fechaHora)
                    .setPositiveButton("Entendido", null)
                    .show();
        });

        return fila;
    }

    private int obtenerColorTipo(String tipo) {
        if ("Calendario".equalsIgnoreCase(tipo)) return Color.parseColor("#D8E5F8");
        if ("Respiración".equalsIgnoreCase(tipo)) return Color.parseColor("#D5ECDD");
        if ("Emoción".equalsIgnoreCase(tipo)) return Color.parseColor("#FBD5C3");
        if ("Perfil".equalsIgnoreCase(tipo)) return Color.parseColor("#F7D4CC");
        return Color.parseColor("#E3EDF9");
    }

    private int dp(int valor) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, valor, getResources().getDisplayMetrics()));
    }
}
