package com.example.proyecto_mobiles.ui.componentes;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.EventoCalendario;
import com.example.proyecto_mobiles.ui.util.FechasCalendarioUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarioTrimestralVista extends View {

    public interface OnDiaSeleccionadoListener {
        void alSeleccionarDia(String fechaIso);
    }

    private static final String[] NOMBRES_MESES = {
            "Ene", "Feb", "Mar", "Abr", "May", "Jun",
            "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    };
    private static final String[] DIAS_SEMANA = {"L", "M", "M", "J", "V", "S", "D"};

    private final Paint pinturaFondo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaBorde = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaTitulo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaSemana = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaDia = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaDiaBlanco = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaHoy = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaEvento = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaPunto = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rectTarjeta = new RectF();
    private final RectF rectEvento = new RectF();

    private final int[] aniosMostrados = new int[3];
    private final int[] mesesMostrados = new int[3]; // 1..12
    private int desplazamientoMeses = 0;

    private RepositorioEmocional.MarcasCalendario marcas = new RepositorioEmocional.MarcasCalendario();
    private OnDiaSeleccionadoListener listenerDia;

    private static class CeldaDia {
        RectF limites;
        String fechaIso;
    }

    private final List<CeldaDia> celdas = new ArrayList<>();

    public CalendarioTrimestralVista(Context contexto) {
        super(contexto);
        inicializar();
    }

    public CalendarioTrimestralVista(Context contexto, @Nullable AttributeSet attrs) {
        super(contexto, attrs);
        inicializar();
    }

    public CalendarioTrimestralVista(Context contexto, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(contexto, attrs, defStyleAttr);
        inicializar();
    }

    private void inicializar() {
        pinturaFondo.setColor(Color.WHITE);
        pinturaFondo.setStyle(Paint.Style.FILL);

        pinturaBorde.setColor(Color.parseColor("#D7E3F0"));
        pinturaBorde.setStyle(Paint.Style.STROKE);
        pinturaBorde.setStrokeWidth(dp(1f));

        pinturaTitulo.setColor(Color.parseColor("#22303F"));
        pinturaTitulo.setTextAlign(Paint.Align.CENTER);
        pinturaTitulo.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        pinturaTitulo.setTextSize(sp(11.5f));

        pinturaSemana.setColor(Color.parseColor("#5C6B7A"));
        pinturaSemana.setTextAlign(Paint.Align.CENTER);
        pinturaSemana.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        pinturaSemana.setTextSize(sp(7.8f));

        pinturaDia.setColor(Color.parseColor("#22303F"));
        pinturaDia.setTextAlign(Paint.Align.CENTER);
        pinturaDia.setTextSize(sp(8f));

        pinturaDiaBlanco.setColor(Color.WHITE);
        pinturaDiaBlanco.setTextAlign(Paint.Align.CENTER);
        pinturaDiaBlanco.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        pinturaDiaBlanco.setTextSize(sp(8f));

        pinturaHoy.setColor(Color.parseColor("#4E8C69"));
        pinturaHoy.setStyle(Paint.Style.STROKE);
        pinturaHoy.setStrokeWidth(dp(1.4f));

        recalcularTrimestre();
    }

    public void moverMeses(int deltaMeses) {
        desplazamientoMeses += deltaMeses;
        recalcularTrimestre();
        invalidate();
    }

    public void irAHoy() {
        desplazamientoMeses = 0;
        recalcularTrimestre();
        invalidate();
    }

    public String obtenerTituloRango() {
        String inicio = NOMBRES_MESES[mesesMostrados[0] - 1] + " " + aniosMostrados[0];
        String fin = NOMBRES_MESES[mesesMostrados[2] - 1] + " " + aniosMostrados[2];
        return inicio + " — " + fin;
    }

    private void recalcularTrimestre() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.add(Calendar.MONTH, desplazamientoMeses - 1);
        for (int i = 0; i < 3; i++) {
            aniosMostrados[i] = cal.get(Calendar.YEAR);
            mesesMostrados[i] = cal.get(Calendar.MONTH) + 1;
            cal.add(Calendar.MONTH, 1);
        }
    }

    public void establecerMarcas(RepositorioEmocional.MarcasCalendario nuevasMarcas) {
        this.marcas = nuevasMarcas != null ? nuevasMarcas : new RepositorioEmocional.MarcasCalendario();
        invalidate();
    }

    public void establecerListenerDia(OnDiaSeleccionadoListener listener) {
        this.listenerDia = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) return;

        celdas.clear();
        String hoyIso = FechasCalendarioUtil.fechaHoyIso();

        float radio = dp(18f);
        rectTarjeta.set(dp(1f), dp(1f), ancho - dp(1f), alto - dp(1f));
        canvas.drawRoundRect(rectTarjeta, radio, radio, pinturaFondo);
        canvas.drawRoundRect(rectTarjeta, radio, radio, pinturaBorde);

        float margenX = dp(6f);
        float anchoMes = (ancho - margenX * 2f) / 3f;
        float yTitulo = dp(19f);
        float ySemana = dp(33f);
        float yInicioFilas = dp(47f);
        // 6 filas garantizan que cualquier mes (incluso 31 días iniciando en domingo) quepa sin cortes
        float pasoFila = Math.min(dp(22f), (alto - yInicioFilas - dp(10f)) / 6f);

        for (int m = 0; m < 3; m++) {
            int anio = aniosMostrados[m];
            int mes = mesesMostrados[m];
            int totalDias = FechasCalendarioUtil.diasEnMes(anio, mes);
            int diaInicioCol = FechasCalendarioUtil.diaSemanaLunesCero(anio, mes, 1);

            float izqMes = margenX + m * anchoMes;
            float relleno = dp(3f);
            float pasoCol = (anchoMes - relleno * 2f) / 7f;

            String tituloMes = NOMBRES_MESES[mes - 1] + " " + anio;
            canvas.drawText(tituloMes, izqMes + anchoMes / 2f, yTitulo, pinturaTitulo);

            for (int c = 0; c < 7; c++) {
                float cx = izqMes + relleno + pasoCol * (c + 0.5f);
                canvas.drawText(DIAS_SEMANA[c], cx, ySemana, pinturaSemana);
            }

            for (int dia = 1; dia <= totalDias; dia++) {
                int pos = diaInicioCol + (dia - 1);
                int col = pos % 7;
                int fila = pos / 7;
                float cx = izqMes + relleno + pasoCol * (col + 0.5f);
                float cy = yInicioFilas + fila * pasoFila;

                String fechaIso = FechasCalendarioUtil.formatearFechaIso(anio, mes, dia);

                CeldaDia celda = new CeldaDia();
                celda.fechaIso = fechaIso;
                celda.limites = new RectF(cx - pasoCol / 2f, cy - pasoFila * 0.70f,
                        cx + pasoCol / 2f, cy + pasoFila * 0.35f);
                celdas.add(celda);

                EventoCalendario eventoDia = buscarEventoParaFecha(fechaIso);
                if (eventoDia != null) {
                    try {
                        pinturaEvento.setColor(Color.parseColor(eventoDia.colorHex));
                    } catch (Exception e) {
                        pinturaEvento.setColor(Color.parseColor("#82C09A"));
                    }
                    rectEvento.set(cx - pasoCol * 0.46f, cy - pasoFila * 0.60f,
                            cx + pasoCol * 0.46f, cy + pasoFila * 0.22f);
                    canvas.drawRoundRect(rectEvento, dp(4f), dp(4f), pinturaEvento);
                    canvas.drawText(String.valueOf(dia), cx, cy, pinturaDiaBlanco);
                } else {
                    if (fechaIso.equals(hoyIso)) {
                        rectEvento.set(cx - pasoCol * 0.44f, cy - pasoFila * 0.58f,
                                cx + pasoCol * 0.44f, cy + pasoFila * 0.20f);
                        canvas.drawRoundRect(rectEvento, dp(4f), dp(4f), pinturaHoy);
                    }
                    canvas.drawText(String.valueOf(dia), cx, cy, pinturaDia);
                }

                // Puntos discretos debajo del número para registros automáticos de la aplicación
                boolean tieneEmocion = marcas.diasEmociones.contains(fechaIso);
                boolean tieneResp = marcas.diasRespiracion.contains(fechaIso);
                boolean tieneEj = marcas.diasEjercicios.contains(fechaIso);
                float yPunto = cy + dp(4.2f);
                float rPunto = dp(1.7f);
                if (tieneEmocion) {
                    pinturaPunto.setColor(Color.parseColor("#E07A5F"));
                    canvas.drawCircle(cx - dp(3f), yPunto, rPunto, pinturaPunto);
                }
                if (tieneResp) {
                    pinturaPunto.setColor(Color.parseColor("#96B2DB"));
                    canvas.drawCircle(cx, yPunto, rPunto, pinturaPunto);
                }
                if (tieneEj) {
                    pinturaPunto.setColor(Color.parseColor("#82C09A"));
                    canvas.drawCircle(cx + dp(3f), yPunto, rPunto, pinturaPunto);
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && listenerDia != null) {
            float x = event.getX();
            float y = event.getY();
            for (CeldaDia celda : celdas) {
                if (celda.limites.contains(x, y)) {
                    listenerDia.alSeleccionarDia(celda.fechaIso);
                    performClick();
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Nullable
    private EventoCalendario buscarEventoParaFecha(String fechaIso) {
        for (EventoCalendario ev : marcas.eventosPersonales) {
            if (FechasCalendarioUtil.estaEnRangoInclusivo(fechaIso, ev.fechaInicio, ev.fechaFin)) {
                return ev;
            }
        }
        return null;
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private float sp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
    }
}
