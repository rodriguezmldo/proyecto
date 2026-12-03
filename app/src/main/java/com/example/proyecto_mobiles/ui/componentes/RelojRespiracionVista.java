package com.example.proyecto_mobiles.ui.componentes;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

public class RelojRespiracionVista extends View {

    private final Paint pinturaAnilloExterior = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaCirculoMenta = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaArcoProgreso = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaManecilla = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinturaFlecha = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF limitesArco = new RectF();
    private final Path rutaFlecha = new Path();

    private float anguloProgreso = 0f;
    private float factorExpansion = 0.25f;

    public RelojRespiracionVista(Context contexto) {
        super(contexto);
        inicializar();
    }

    public RelojRespiracionVista(Context contexto, @Nullable AttributeSet attrs) {
        super(contexto, attrs);
        inicializar();
    }

    public RelojRespiracionVista(Context contexto, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(contexto, attrs, defStyleAttr);
        inicializar();
    }

    private void inicializar() {
        pinturaAnilloExterior.setStyle(Paint.Style.FILL);
        pinturaAnilloExterior.setColor(Color.parseColor("#D8EDE0"));

        pinturaCirculoMenta.setStyle(Paint.Style.FILL);

        pinturaArcoProgreso.setStyle(Paint.Style.STROKE);
        pinturaArcoProgreso.setColor(Color.parseColor("#538D6B"));
        pinturaArcoProgreso.setStrokeCap(Paint.Cap.ROUND);
        pinturaArcoProgreso.setStrokeWidth(dp(4.5f));

        pinturaManecilla.setStyle(Paint.Style.STROKE);
        pinturaManecilla.setColor(Color.parseColor("#2B3D4F"));
        pinturaManecilla.setStrokeCap(Paint.Cap.ROUND);
        pinturaManecilla.setStrokeWidth(dp(2.2f));

        pinturaFlecha.setStyle(Paint.Style.FILL);
        pinturaFlecha.setColor(Color.parseColor("#2B3D4F"));
    }

    public void actualizarProgreso(float anguloGrados, float fraccionExpansion) {
        this.anguloProgreso = anguloGrados;
        this.factorExpansion = Math.max(0f, Math.min(1f, fraccionExpansion));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int ancho = getWidth();
        int alto = getHeight();
        if (ancho <= 0 || alto <= 0) return;

        float cx = ancho / 2f;
        float cy = alto / 2f;
        float radioMax = Math.min(ancho, alto) / 2f - dp(8f);

        // El halo exterior se expande o contrae siguiendo la fase de respiración
        float radioHalo = radioMax * (0.86f + 0.14f * factorExpansion);
        canvas.drawCircle(cx, cy, radioHalo, pinturaAnilloExterior);

        float radioInterior = radioMax * 0.84f;
        pinturaCirculoMenta.setShader(new LinearGradient(
                cx, cy - radioInterior, cx, cy + radioInterior,
                Color.parseColor("#CBE8D5"),
                Color.parseColor("#82C09A"),
                Shader.TileMode.CLAMP
        ));
        canvas.drawCircle(cx, cy, radioInterior, pinturaCirculoMenta);

        if (anguloProgreso > 0.5f) {
            limitesArco.set(cx - radioInterior, cy - radioInterior, cx + radioInterior, cy + radioInterior);
            canvas.drawArc(limitesArco, -90f, anguloProgreso, false, pinturaArcoProgreso);
        }

        canvas.drawLine(cx, cy, cx + radioInterior * 0.42f, cy, pinturaManecilla);

        // Dibuja la manecilla giratoria y la punta de flecha desde las 12 en punto (-90°)
        double rad = Math.toRadians(anguloProgreso - 90.0);
        float largo = radioInterior * 0.66f;
        float finX = cx + (float) (Math.cos(rad) * largo);
        float finY = cy + (float) (Math.sin(rad) * largo);
        canvas.drawLine(cx, cy, finX, finY, pinturaManecilla);

        float tamFlecha = dp(7f);
        float puntaX = cx + (float) (Math.cos(rad) * (largo + dp(4f)));
        float puntaY = cy + (float) (Math.sin(rad) * (largo + dp(4f)));
        double izqRad = rad + Math.toRadians(150);
        double derRad = rad - Math.toRadians(150);
        rutaFlecha.reset();
        rutaFlecha.moveTo(puntaX, puntaY);
        rutaFlecha.lineTo(puntaX + (float) (Math.cos(izqRad) * tamFlecha), puntaY + (float) (Math.sin(izqRad) * tamFlecha));
        rutaFlecha.lineTo(puntaX + (float) (Math.cos(derRad) * tamFlecha), puntaY + (float) (Math.sin(derRad) * tamFlecha));
        rutaFlecha.close();
        canvas.drawPath(rutaFlecha, pinturaFlecha);

        canvas.drawCircle(cx, cy, dp(4.5f), pinturaFlecha);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
