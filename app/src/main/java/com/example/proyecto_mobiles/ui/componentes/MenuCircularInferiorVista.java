package com.example.proyecto_mobiles.ui.componentes;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.RegistroEmocional;
import com.example.proyecto_mobiles.ui.ayuda.AyudaActivity;
import com.example.proyecto_mobiles.ui.ayuda.EjerciciosActivity;
import com.example.proyecto_mobiles.ui.ayuda.RespiracionActivity;
import com.example.proyecto_mobiles.ui.configuracion.ConfiguracionActivity;
import com.example.proyecto_mobiles.ui.principal.EstadisticasActivity;
import com.example.proyecto_mobiles.ui.principal.EvaluacionCheckingActivity;
import com.example.proyecto_mobiles.ui.principal.HistorialEmocionalActivity;
import com.example.proyecto_mobiles.ui.principal.InicioActivity;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;

public class MenuCircularInferiorVista extends FrameLayout {

    public static final int PESTANA_NINGUNA = 0;
    public static final int PESTANA_INICIO = 1;
    public static final int PESTANA_ESTADISTICAS = 2;
    public static final int PESTANA_HISTORIAL = 3;
    public static final int PESTANA_CONFIGURACION = 4;

    private static final int MODO_CERRADO = 0;
    private static final int MODO_MENU_PRINCIPAL = 1;
    private static final int MODO_QUIZ_RAPIDO = 2;

    private static final float[] ANGULOS_MENU_PRINCIPAL = {152f, 112f, 68f, 28f};
    private static final float[] ANGULOS_QUIZ_RAPIDO = {160f, 125f, 90f, 55f, 20f};

    public interface OnEmocionRapidaRegistradaListener {
        void alRegistrarEmocionRapida(RegistroEmocional registro);
    }

    private View veloFondo;
    private View btnCrisisFlotante;
    private View puntoNotificacionConfig;
    private ImageButton btnCentralCircular;
    private TextView tvEtiquetaQuizRapido;

    private View[] itemsMenuPrincipal;
    private View[] itemsQuizRapido;

    private int modoActual = MODO_CERRADO;
    private int pestanaActual = PESTANA_NINGUNA;
    private OnEmocionRapidaRegistradaListener listenerEmocionRapida;

    public MenuCircularInferiorVista(@NonNull Context contexto) {
        super(contexto);
        inicializar(contexto);
    }

    public MenuCircularInferiorVista(@NonNull Context contexto, @Nullable AttributeSet attrs) {
        super(contexto, attrs);
        inicializar(contexto);
    }

    public MenuCircularInferiorVista(@NonNull Context contexto, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(contexto, attrs, defStyleAttr);
        inicializar(contexto);
    }

    private void inicializar(Context contexto) {
        setClipChildren(false);
        setClipToPadding(false);
        LayoutInflater.from(contexto).inflate(R.layout.view_menu_circular_inferior, this, true);

        veloFondo = findViewById(R.id.veloMenuCircular);
        btnCrisisFlotante = findViewById(R.id.btnCrisisFlotante);
        puntoNotificacionConfig = findViewById(R.id.puntoNotificacionConfig);
        btnCentralCircular = findViewById(R.id.btnCentralCircular);
        tvEtiquetaQuizRapido = findViewById(R.id.tvEtiquetaQuizRapido);

        itemsMenuPrincipal = new View[]{
                findViewById(R.id.itemCircularChecking),
                findViewById(R.id.itemCircularRespirar),
                findViewById(R.id.itemCircularEjercicios),
                findViewById(R.id.itemCircularAyuda)
        };

        itemsQuizRapido = new View[]{
                findViewById(R.id.itemRapidoAlegria),
                findViewById(R.id.itemRapidoTristeza),
                findViewById(R.id.itemRapidoEnojo),
                findViewById(R.id.itemRapidoAburrimiento),
                findViewById(R.id.itemRapidoAnsiedad)
        };

        // Toque corto: menú principal; pulsación larga: Emotional Quiz Fast
        btnCentralCircular.setOnClickListener(v -> {
            if (modoActual == MODO_CERRADO) {
                abrirMenuPrincipal();
            } else {
                cerrarMenuActual(null);
            }
        });

        btnCentralCircular.setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            if (modoActual == MODO_QUIZ_RAPIDO) {
                cerrarMenuActual(null);
            } else if (modoActual == MODO_MENU_PRINCIPAL) {
                cerrarGrupoAnimado(itemsMenuPrincipal, this::abrirQuizRapido);
            } else {
                abrirQuizRapido();
            }
            return true;
        });

        veloFondo.setOnClickListener(v -> cerrarMenuActual(null));

        vincularAccionCircular(itemsMenuPrincipal[0], findViewById(R.id.btnCircularChecking), EvaluacionCheckingActivity.class);
        vincularAccionCircular(itemsMenuPrincipal[1], findViewById(R.id.btnCircularRespirar), RespiracionActivity.class);
        vincularAccionCircular(itemsMenuPrincipal[2], findViewById(R.id.btnCircularEjercicios), EjerciciosActivity.class);
        vincularAccionCircular(itemsMenuPrincipal[3], findViewById(R.id.btnCircularAyuda), AyudaActivity.class);

        vincularEmocionRapida(itemsQuizRapido[0], findViewById(R.id.btnRapidoAlegria), EmocionesUtil.ALEGRIA);
        vincularEmocionRapida(itemsQuizRapido[1], findViewById(R.id.btnRapidoTristeza), EmocionesUtil.TRISTEZA);
        vincularEmocionRapida(itemsQuizRapido[2], findViewById(R.id.btnRapidoEnojo), EmocionesUtil.ENOJO);
        vincularEmocionRapida(itemsQuizRapido[3], findViewById(R.id.btnRapidoAburrimiento), EmocionesUtil.ABURRIMIENTO);
        vincularEmocionRapida(itemsQuizRapido[4], findViewById(R.id.btnRapidoAnsiedad), EmocionesUtil.ANSIEDAD);

        btnCrisisFlotante.setOnClickListener(v -> navegarHacia(AyudaActivity.class, true));

        findViewById(R.id.pestanaInicio).setOnClickListener(v -> {
            if (pestanaActual != PESTANA_INICIO) navegarHacia(InicioActivity.class, false);
            else if (estaAbierto()) cerrarMenuActual(null);
        });
        findViewById(R.id.pestanaEstadisticas).setOnClickListener(v -> {
            if (pestanaActual != PESTANA_ESTADISTICAS) navegarHacia(EstadisticasActivity.class, false);
            else if (estaAbierto()) cerrarMenuActual(null);
        });
        findViewById(R.id.pestanaHistorial).setOnClickListener(v -> {
            if (pestanaActual != PESTANA_HISTORIAL) navegarHacia(HistorialEmocionalActivity.class, false);
            else if (estaAbierto()) cerrarMenuActual(null);
        });
        findViewById(R.id.pestanaConfiguracion).setOnClickListener(v -> {
            if (pestanaActual != PESTANA_CONFIGURACION) navegarHacia(ConfiguracionActivity.class, false);
            else if (estaAbierto()) cerrarMenuActual(null);
        });
    }

    public void configurar(int pestanaActiva, boolean mostrarBotonCrisis) {
        this.pestanaActual = pestanaActiva;
        btnCrisisFlotante.setVisibility(mostrarBotonCrisis ? View.VISIBLE : View.GONE);

        findViewById(R.id.indicadorInicio).setVisibility(pestanaActiva == PESTANA_INICIO ? View.VISIBLE : View.GONE);
        findViewById(R.id.indicadorEstadisticas).setVisibility(pestanaActiva == PESTANA_ESTADISTICAS ? View.VISIBLE : View.GONE);
        findViewById(R.id.indicadorHistorial).setVisibility(pestanaActiva == PESTANA_HISTORIAL ? View.VISIBLE : View.GONE);
        findViewById(R.id.indicadorConfiguracion).setVisibility(pestanaActiva == PESTANA_CONFIGURACION ? View.VISIBLE : View.GONE);

        restablecerEstadoCerrado();
        actualizarIndicadorPerfil();
    }

    public void alReanudarPantalla() {
        restablecerEstadoCerrado();
        actualizarIndicadorPerfil();
    }

    public void actualizarIndicadorPerfil() {
        RepositorioEmocional.obtenerInstancia(getContext()).estaPerfilCompleto(completo ->
                puntoNotificacionConfig.setVisibility(completo ? View.GONE : View.VISIBLE));
    }

    public void establecerListenerEmocionRapida(OnEmocionRapidaRegistradaListener listener) {
        this.listenerEmocionRapida = listener;
    }

    public boolean estaAbierto() {
        return modoActual != MODO_CERRADO;
    }

    // Cierra el submenú y cancela pulsaciones pendientes al cambiar de pantalla
    public void restablecerEstadoCerrado() {
        modoActual = MODO_CERRADO;
        if (btnCentralCircular != null) {
            btnCentralCircular.cancelLongPress();
            btnCentralCircular.animate().cancel();
            btnCentralCircular.setRotation(0f);
            btnCentralCircular.setScaleX(1f);
            btnCentralCircular.setScaleY(1f);
        }
        if (veloFondo != null) {
            veloFondo.animate().cancel();
            veloFondo.setAlpha(0f);
            veloFondo.setVisibility(View.GONE);
        }
        if (tvEtiquetaQuizRapido != null) {
            tvEtiquetaQuizRapido.animate().cancel();
            tvEtiquetaQuizRapido.setAlpha(0f);
            tvEtiquetaQuizRapido.setVisibility(View.GONE);
        }
        ocultarGrupoInmediato(itemsMenuPrincipal);
        ocultarGrupoInmediato(itemsQuizRapido);
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != VISIBLE) {
            restablecerEstadoCerrado();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        restablecerEstadoCerrado();
        super.onDetachedFromWindow();
    }

    private void ocultarGrupoInmediato(View[] grupo) {
        if (grupo == null) return;
        for (View item : grupo) {
            item.animate().cancel();
            item.setTranslationX(0f);
            item.setTranslationY(0f);
            item.setScaleX(0.35f);
            item.setScaleY(0.35f);
            item.setAlpha(0f);
            item.setVisibility(View.GONE);
        }
    }

    private void abrirMenuPrincipal() {
        modoActual = MODO_MENU_PRINCIPAL;
        mostrarVelo();
        tvEtiquetaQuizRapido.setVisibility(View.GONE);
        btnCentralCircular.animate().rotation(90f).scaleX(1.08f).scaleY(1.08f).setDuration(210).start();
        abrirGrupoAnimado(itemsMenuPrincipal, ANGULOS_MENU_PRINCIPAL, 122f);
    }

    private void abrirQuizRapido() {
        modoActual = MODO_QUIZ_RAPIDO;
        mostrarVelo();
        btnCentralCircular.animate().rotation(180f).scaleX(1.10f).scaleY(1.10f).setDuration(230).start();

        tvEtiquetaQuizRapido.setVisibility(View.VISIBLE);
        tvEtiquetaQuizRapido.setAlpha(0f);
        tvEtiquetaQuizRapido.animate().alpha(1f).setDuration(200).start();

        abrirGrupoAnimado(itemsQuizRapido, ANGULOS_QUIZ_RAPIDO, 132f);
    }

    public void cerrarMenuActual(@Nullable Runnable alTerminar) {
        if (modoActual == MODO_CERRADO) {
            if (alTerminar != null) alTerminar.run();
            return;
        }
        View[] grupoActivo = (modoActual == MODO_QUIZ_RAPIDO) ? itemsQuizRapido : itemsMenuPrincipal;
        modoActual = MODO_CERRADO;

        veloFondo.animate().alpha(0f).setDuration(160)
                .withEndAction(() -> veloFondo.setVisibility(View.GONE)).start();
        tvEtiquetaQuizRapido.animate().alpha(0f).setDuration(140)
                .withEndAction(() -> tvEtiquetaQuizRapido.setVisibility(View.GONE)).start();
        btnCentralCircular.animate().rotation(0f).scaleX(1f).scaleY(1f).setDuration(170).start();

        cerrarGrupoAnimado(grupoActivo, alTerminar);
    }

    private void mostrarVelo() {
        if (veloFondo.getVisibility() != View.VISIBLE) {
            veloFondo.setVisibility(View.VISIBLE);
            veloFondo.setAlpha(0f);
        }
        veloFondo.animate().alpha(1f).setDuration(190).start();
    }

    private void abrirGrupoAnimado(View[] items, float[] angulos, float radioBaseDp) {
        int anchoPantalla = getWidth() > 0 ? getWidth() : getResources().getDisplayMetrics().widthPixels;
        float radio = Math.min(dp(radioBaseDp), anchoPantalla * 0.39f);
        float elevacionY = dp(38f);

        OvershootInterpolator interpolador = new OvershootInterpolator(1.22f);
        for (int i = 0; i < items.length; i++) {
            View item = items[i];
            double rad = Math.toRadians(angulos[i]);
            float destinoX = (float) (Math.cos(rad) * radio);
            float destinoY = -(float) (Math.sin(rad) * radio * 0.88f) - elevacionY;

            item.setVisibility(View.VISIBLE);
            item.setTranslationX(0f);
            item.setTranslationY(0f);
            item.setScaleX(0.35f);
            item.setScaleY(0.35f);
            item.setAlpha(0f);

            item.animate()
                    .translationX(destinoX)
                    .translationY(destinoY)
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setStartDelay(i * 20L)
                    .setDuration(240)
                    .setInterpolator(interpolador)
                    .withEndAction(null)
                    .start();
        }
    }

    private void cerrarGrupoAnimado(View[] items, @Nullable Runnable alFinalizar) {
        AccelerateInterpolator interpolador = new AccelerateInterpolator();
        for (int i = 0; i < items.length; i++) {
            final View item = items[i];
            final boolean esUltimo = (i == items.length - 1);
            item.animate()
                    .translationX(0f)
                    .translationY(0f)
                    .scaleX(0.3f)
                    .scaleY(0.3f)
                    .alpha(0f)
                    .setStartDelay(0)
                    .setDuration(150)
                    .setInterpolator(interpolador)
                    .withEndAction(() -> {
                        item.setVisibility(View.GONE);
                        if (esUltimo && alFinalizar != null) {
                            alFinalizar.run();
                        }
                    })
                    .start();
        }
    }

    private void vincularAccionCircular(View contenedor, View boton, Class<?> destino) {
        View.OnClickListener accion = v -> cerrarMenuActual(() -> navegarHacia(destino, false));
        contenedor.setOnClickListener(accion);
        boton.setOnClickListener(accion);
    }

    private void vincularEmocionRapida(View contenedor, View boton, String emocion) {
        View.OnClickListener accion = v -> cerrarMenuActual(() ->
                RepositorioEmocional.obtenerInstancia(getContext()).guardarEmocionRapida(
                        emocion,
                        registro -> {
                            Toast.makeText(getContext(),
                                    "Emotional Quiz Fast: " + emocion + " registrada (" + registro.fechaHora + ")",
                                    Toast.LENGTH_SHORT).show();
                            if (listenerEmocionRapida != null) {
                                listenerEmocionRapida.alRegistrarEmocionRapida(registro);
                            }
                        }
                )
        );
        contenedor.setOnClickListener(accion);
        boton.setOnClickListener(accion);
    }

    private void navegarHacia(Class<?> claseDestino, boolean modoCrisis) {
        restablecerEstadoCerrado();
        Context contexto = getContext();
        if (!(contexto instanceof Activity)) return;
        Activity actual = (Activity) contexto;
        if (actual.getClass().equals(claseDestino) && !modoCrisis) {
            return;
        }
        Intent intent = new Intent(actual, claseDestino);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (modoCrisis) {
            intent.putExtra(AyudaActivity.EXTRA_MODO_CRISIS, true);
        }
        actual.startActivity(intent);
        actual.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
