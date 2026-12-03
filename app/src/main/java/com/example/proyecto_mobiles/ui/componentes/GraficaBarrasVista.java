package com.example.proyecto_mobiles.ui.componentes;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Locale;

public class GraficaBarrasVista extends View {

    private final Paint pinturaFondo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaMarco = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaGuia = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaEje = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaBarra = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaTextoEje = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaTituloEjeY = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaValor = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaEtiquetaX = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaVacio = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rectFondo = new RectF();
    private final RectF rectBarra = new RectF();

    private float[] valores = new float[0];
    private String[] etiquetas = new String[0];
    private int[] colores = new int[0];
    private String tituloEjeY = "Cantidad";
    private String mensajeVacio = "Aún no hay registros en este periodo";
    private boolean esPorcentaje = false;

    public GraficaBarrasVista(Context contexto) {
        super(contexto);
        inicializar();
    }

    public GraficaBarrasVista(Context contexto, @Nullable AttributeSet attrs) {
        super(contexto, attrs);
        inicializar();
    }

    public GraficaBarrasVista(Context contexto, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(contexto, attrs, defStyleAttr);
        inicializar();
    }

    private void inicializar() {
        pinturaFondo.setColor(Color.WHITE);
        pinturaFondo.setStyle(Paint.Style.FILL);

        pinturaMarco.setColor(Color.parseColor("#D7E3F0"));
        pinturaMarco.setStyle(Paint.Style.STROKE);
        pinturaMarco.setStrokeWidth(dp(1f));

        pinturaGuia.setColor(Color.parseColor("#EAF0F6"));
        pinturaGuia.setStyle(Paint.Style.STROKE);
        pinturaGuia.setStrokeWidth(dp(1f));

        pinturaEje.setColor(Color.parseColor("#B8C7D9"));
        pinturaEje.setStyle(Paint.Style.STROKE);
        pinturaEje.setStrokeWidth(dp(1.2f));

        pinturaBarra.setStyle(Paint.Style.FILL);

        pinturaTextoEje.setColor(Color.parseColor("#5C6B7A"));
        pinturaTextoEje.setTextAlign(Paint.Align.RIGHT);
        pinturaTextoEje.setTextSize(sp(9.5f));

        pinturaTituloEjeY.setColor(Color.parseColor("#5C6B7A"));
        pinturaTituloEjeY.setTextAlign(Paint.Align.CENTER);
        pinturaTituloEjeY.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        pinturaTituloEjeY.setTextSize(sp(9.5f));

        pinturaValor.setColor(Color.parseColor("#22303F"));
        pinturaValor.setTextAlign(Paint.Align.CENTER);
        pinturaValor.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        pinturaValor.setTextSize(sp(10f));

        pinturaEtiquetaX.setColor(Color.parseColor("#22303F"));
        pinturaEtiquetaX.setTextAlign(Paint.Align.CENTER);
        pinturaEtiquetaX.setTextSize(sp(9.5f));

        pinturaVacio.setColor(Color.parseColor("#768595"));
        pinturaVacio.setTextAlign(Paint.Align.CENTER);
        pinturaVacio.setTextSize(sp(12.5f));
    }

    public void configurarDatos(float[] valores, String[] etiquetas, int[] colores,
                                String tituloEjeY, boolean esPorcentaje, String mensajeVacio) {
        this.valores = valores != null ? valores.clone() : new float[0];
        this.etiquetas = etiquetas != null ? etiquetas.clone() : new String[0];
        this.colores = colores != null ? colores.clone() : new int[0];
        this.tituloEjeY = tituloEjeY != null ? tituloEjeY : "Cantidad";
        this.esPorcentaje = esPorcentaje;
        if (mensajeVacio != null) this.mensajeVacio = mensajeVacio;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) return;

        rectFondo.set(dp(1f), dp(1f), ancho - dp(1f), alto - dp(1f));
        canvas.drawRoundRect(rectFondo, dp(16f), dp(16f), pinturaFondo);
        canvas.drawRoundRect(rectFondo, dp(16f), dp(16f), pinturaMarco);

        boolean hayDatos = false;
        float maximo = 0f;
        for (float v : valores) {
            if (v > 0f) hayDatos = true;
            if (v > maximo) maximo = v;
        }

        float izqGrafica = dp(48f);
        float derGrafica = ancho - dp(14f);
        float supGrafica = dp(18f);
        float infGrafica = alto - dp(28f);
        float altoGrafica = infGrafica - supGrafica;

        canvas.save();
        canvas.rotate(-90f, dp(13f), supGrafica + altoGrafica / 2f);
        canvas.drawText(tituloEjeY, dp(13f), supGrafica + altoGrafica / 2f + dp(3f), pinturaTituloEjeY);
        canvas.restore();

        // Escala fija a 100% para emociones o dinámica según el valor máximo
        float topeEscala = esPorcentaje ? 100f : Math.max(4f, (float) Math.ceil(maximo));
        int pasos = 4;

        for (int p = 0; p <= pasos; p++) {
            float fraccion = (float) p / pasos;
            float y = infGrafica - (altoGrafica * fraccion);
            canvas.drawLine(izqGrafica, y, derGrafica, y, p == 0 ? pinturaEje : pinturaGuia);

            float valorMarca = topeEscala * fraccion;
            String textoMarca = esPorcentaje
                    ? Math.round(valorMarca) + "%"
                    : String.valueOf(Math.round(valorMarca));
            canvas.drawText(textoMarca, izqGrafica - dp(5f), y + dp(3.5f), pinturaTextoEje);
        }

        canvas.drawLine(izqGrafica, supGrafica, izqGrafica, infGrafica, pinturaEje);

        // Si todas las barras están en cero, muestra el mensaje de estado vacío
        if (!hayDatos || valores.length == 0) {
            canvas.drawText(mensajeVacio, izqGrafica + (derGrafica - izqGrafica) / 2f,
                    supGrafica + altoGrafica / 2f, pinturaVacio);
            return;
        }

        int n = valores.length;
        float anchoSlot = (derGrafica - izqGrafica) / n;
        float anchoBarra = Math.min(dp(28f), anchoSlot * 0.48f);
        float radio = dp(6f);

        for (int i = 0; i < n; i++) {
            float v = Math.max(0f, valores[i]);
            float cx = izqGrafica + anchoSlot * (i + 0.5f);

            if (v > 0f) {
                float altura = Math.max(dp(4f), (v / topeEscala) * altoGrafica);
                float top = infGrafica - altura;
                int color = (i < colores.length) ? colores[i] : Color.parseColor("#82C09A");
                pinturaBarra.setColor(color);
                rectBarra.set(cx - anchoBarra / 2f, top, cx + anchoBarra / 2f, infGrafica);
                canvas.drawRoundRect(rectBarra, radio, radio, pinturaBarra);

                String txtValor = esPorcentaje
                        ? String.format(Locale.getDefault(), "%.0f%%", v)
                        : String.valueOf(Math.round(v));
                canvas.drawText(txtValor, cx, Math.max(supGrafica - dp(3f), top - dp(4f)), pinturaValor);
            }

            if (i < etiquetas.length) {
                String etiq = etiquetas[i];
                if (etiq.length() > 10) etiq = etiq.substring(0, 9) + ".";
                canvas.drawText(etiq, cx, alto - dp(10f), pinturaEtiquetaX);
            }
        }
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}
