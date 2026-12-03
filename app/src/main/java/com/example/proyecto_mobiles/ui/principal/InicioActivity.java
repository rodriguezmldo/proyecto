package com.example.proyecto_mobiles.ui.principal;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.ConsejoDiario;
import com.example.proyecto_mobiles.modelo.EventoCalendario;
import com.example.proyecto_mobiles.ui.componentes.CalendarioTrimestralVista;
import com.example.proyecto_mobiles.ui.componentes.GraficaBarrasVista;
import com.example.proyecto_mobiles.ui.componentes.MenuCircularInferiorVista;
import com.example.proyecto_mobiles.ui.util.FechasCalendarioUtil;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class InicioActivity extends AppCompatActivity {

    private static final String[] COLORES_EVENTO = {
            "#82C09A", "#96B2DB", "#F5A683", "#E07A5F", "#F4C430", "#9B7EDE"
    };

    private TextView tvSaludo;
    private TextView tvTituloConsejo;
    private TextView tvTextoConsejo;
    private View puntoNotificaciones;
    private CalendarioTrimestralVista calendarioVista;
    private LinearLayout contenedorEventosHome;
    private GraficaBarrasVista graficaInicio;
    private MenuCircularInferiorVista menuCircular;

    private RepositorioEmocional repositorio;
    private List<ConsejoDiario> consejos = new ArrayList<>();
    private RepositorioEmocional.MarcasCalendario marcasActuales = new RepositorioEmocional.MarcasCalendario();
    private int indiceConsejo = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizInicio));

        repositorio = RepositorioEmocional.obtenerInstancia(this);

        tvSaludo = findViewById(R.id.tvSaludoInicio);
        tvTituloConsejo = findViewById(R.id.tvTituloConsejoDiario);
        tvTextoConsejo = findViewById(R.id.tvTextoConsejoDiario);
        puntoNotificaciones = findViewById(R.id.puntoNotificacionesInicio);
        calendarioVista = findViewById(R.id.calendarioTrimestral);
        contenedorEventosHome = findViewById(R.id.contenedorEventosPersonalesHome);
        graficaInicio = findViewById(R.id.graficaInicio);
        menuCircular = findViewById(R.id.menuCircularInferior);

        menuCircular.configurar(MenuCircularInferiorVista.PESTANA_INICIO, true);
        menuCircular.establecerListenerEmocionRapida(registro -> recargarDatosHome());

        findViewById(R.id.btnNotificacionesInicio).setOnClickListener(v -> {
            startActivity(new Intent(this, NotificacionesActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        findViewById(R.id.tarjetaConsejoDiario).setOnClickListener(v -> mostrarSiguienteConsejo());
        findViewById(R.id.btnAgregarEventoCalendario).setOnClickListener(v -> mostrarDialogoCrearEvento(null));

        calendarioVista.establecerListenerDia(this::mostrarDetalleDiaCalendario);

        TextView tvRangoCalendario = findViewById(R.id.tvRangoCalendario);
        tvRangoCalendario.setText(calendarioVista.obtenerTituloRango());
        findViewById(R.id.btnMesAnterior).setOnClickListener(v -> {
            calendarioVista.moverMeses(-1);
            tvRangoCalendario.setText(calendarioVista.obtenerTituloRango());
        });
        findViewById(R.id.btnMesSiguiente).setOnClickListener(v -> {
            calendarioVista.moverMeses(1);
            tvRangoCalendario.setText(calendarioVista.obtenerTituloRango());
        });
        tvRangoCalendario.setOnClickListener(v -> {
            calendarioVista.irAHoy();
            tvRangoCalendario.setText(calendarioVista.obtenerTituloRango());
        });

        View.OnClickListener irAEstadisticas = v -> {
            startActivity(new Intent(this, EstadisticasActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        };
        findViewById(R.id.btnVerMasEstadisticas).setOnClickListener(irAEstadisticas);
        graficaInicio.setOnClickListener(irAEstadisticas);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (menuCircular.estaAbierto()) {
                    menuCircular.cerrarMenuActual(null);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        menuCircular.alReanudarPantalla();
        // Al volver a Inicio sincroniza pendientes con Volley y refresca todo el resumen
        repositorio.sincronizarAutomaticamente();
        recargarDatosHome();
    }

    private void recargarDatosHome() {
        repositorio.obtenerUsuarioActivo(usuario -> {
            if (usuario != null) {
                tvSaludo.setText("Hola, \"@" + usuario.nombreUsuario + "\"");
            }
        });

        repositorio.contarNotificacionesNoLeidas(noLeidas ->
                puntoNotificaciones.setVisibility(noLeidas > 0 ? View.VISIBLE : View.GONE));

        repositorio.obtenerConsejosLocales(lista -> {
            consejos = lista;
            if (!consejos.isEmpty()) {
                indiceConsejo = indiceConsejo % consejos.size();
                ConsejoDiario actual = consejos.get(indiceConsejo);
                tvTituloConsejo.setText("Consejo diario · " + actual.titulo);
                tvTextoConsejo.setText(actual.contenido);
            }
        });

        repositorio.obtenerMarcasCalendario(marcas -> {
            marcasActuales = marcas;
            calendarioVista.establecerMarcas(marcas);
            renderizarEventosPersonales(marcas.eventosPersonales);
        });

        repositorio.obtenerEstadisticasReales("Todos", est -> {
            float[] valores = new float[]{
                    est.totalQuizFast,
                    est.totalCheckings,
                    est.totalRespiraciones,
                    est.totalEjercicios
            };
            String[] etiquetas = new String[]{"Emociones", "Checking", "Respiración", "Ejercicios"};
            int[] colores = new int[]{
                    Color.parseColor("#F4C430"),
                    Color.parseColor("#F5A683"),
                    Color.parseColor("#96B2DB"),
                    Color.parseColor("#82C09A")
            };
            graficaInicio.configurarDatos(
                    valores,
                    etiquetas,
                    colores,
                    "Registros",
                    false,
                    "Inicia tu seguimiento para ver tu resumen"
            );
        });
    }

    private void mostrarSiguienteConsejo() {
        if (consejos.isEmpty()) return;
        indiceConsejo = (indiceConsejo + 1) % consejos.size();
        ConsejoDiario actual = consejos.get(indiceConsejo);
        tvTituloConsejo.setText("Consejo diario · " + actual.titulo);
        tvTextoConsejo.setText(actual.contenido);
    }

    private void renderizarEventosPersonales(List<EventoCalendario> eventos) {
        contenedorEventosHome.removeAllViews();
        if (eventos.isEmpty()) {
            TextView vacio = new TextView(this);
            vacio.setText("Sin eventos personales programados. Usa '+ Evento' para agregar uno.");
            vacio.setTextColor(getResources().getColor(R.color.texto_secundario, getTheme()));
            vacio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            contenedorEventosHome.addView(vacio);
            return;
        }

        for (EventoCalendario ev : eventos) {
            LinearLayout fila = new LinearLayout(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(6);
            fila.setLayoutParams(lp);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setPadding(dp(4), dp(4), dp(4), dp(4));

            View colorDot = new View(this);
            LinearLayout.LayoutParams lpDot = new LinearLayout.LayoutParams(dp(12), dp(12));
            lpDot.setMarginEnd(dp(10));
            colorDot.setLayoutParams(lpDot);
            GradientDrawable circulo = new GradientDrawable();
            circulo.setShape(GradientDrawable.OVAL);
            try {
                circulo.setColor(Color.parseColor(ev.colorHex));
            } catch (Exception e) {
                circulo.setColor(Color.parseColor("#82C09A"));
            }
            colorDot.setBackground(circulo);

            String rango = ev.fechaInicio.equals(ev.fechaFin)
                    ? ev.fechaInicio : (ev.fechaInicio + " → " + ev.fechaFin);

            TextView tvInfo = new TextView(this);
            tvInfo.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tvInfo.setText(ev.descripcion + "\n" + rango);
            tvInfo.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
            tvInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);

            fila.addView(colorDot);
            fila.addView(tvInfo);
            fila.setOnClickListener(v -> mostrarOpcionesEvento(ev));
            contenedorEventosHome.addView(fila);
        }
    }

    // Muestra todas las actividades y eventos que coinciden con la fecha tocada
    private void mostrarDetalleDiaCalendario(String fechaIso) {
        StringBuilder sb = new StringBuilder();
        if (marcasActuales.diasEmociones.contains(fechaIso)) {
            sb.append("• Registro emocional o Checking realizado\n");
        }
        if (marcasActuales.diasRespiracion.contains(fechaIso)) {
            sb.append("• Sesión de respiración completada\n");
        }
        if (marcasActuales.diasEjercicios.contains(fechaIso)) {
            sb.append("• Actividad de relajación completada\n");
        }
        for (EventoCalendario ev : marcasActuales.eventosPersonales) {
            if (FechasCalendarioUtil.estaEnRangoInclusivo(fechaIso, ev.fechaInicio, ev.fechaFin)) {
                sb.append("• Evento personal: ").append(ev.descripcion).append("\n");
            }
        }
        if (sb.length() == 0) {
            sb.append("No hay eventos ni registros en esta fecha.");
        }

        new AlertDialog.Builder(this)
                .setTitle("Fecha: " + fechaIso)
                .setMessage(sb.toString().trim())
                .setPositiveButton("Agregar evento aquí", (d, w) -> mostrarDialogoCrearEvento(fechaIso))
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void mostrarOpcionesEvento(EventoCalendario ev) {
        String rango = ev.fechaInicio.equals(ev.fechaFin)
                ? ev.fechaInicio : (ev.fechaInicio + " al " + ev.fechaFin);
        new AlertDialog.Builder(this)
                .setTitle("Evento personal")
                .setMessage(ev.descripcion + "\n\nFecha: " + rango)
                .setNegativeButton("Eliminar", (d, w) ->
                        repositorio.eliminarEventoCalendario(ev, ok -> {
                            Toast.makeText(this, "Evento eliminado", Toast.LENGTH_SHORT).show();
                            recargarDatosHome();
                        }))
                .setPositiveButton("Cerrar", null)
                .show();
    }

    // Permite crear eventos de uno o varios días validando que la fecha final no sea anterior
    private void mostrarDialogoCrearEvento(String fechaInicialSugerida) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        form.setPadding(pad, pad / 2, pad, pad / 2);

        String hoy = fechaInicialSugerida != null ? fechaInicialSugerida : FechasCalendarioUtil.fechaHoyIso();
        final String[] fechaIni = {hoy};
        final String[] fechaFin = {hoy};
        final String[] colorElegido = {COLORES_EVENTO[0]};

        EditText etDesc = new EditText(this);
        etDesc.setHint("Descripción del evento (ej. Examen de Física)");
        form.addView(etDesc);

        TextView tvInicio = crearCampoFechaDialogo("Fecha inicial: " + fechaIni[0]);
        TextView tvFin = crearCampoFechaDialogo("Fecha final: " + fechaFin[0]);
        form.addView(tvInicio);
        form.addView(tvFin);

        tvInicio.setOnClickListener(v -> elegirFecha(fechaIni[0], fecha -> {
            fechaIni[0] = fecha;
            if (fechaFin[0].compareTo(fechaIni[0]) < 0) {
                fechaFin[0] = fechaIni[0];
                tvFin.setText("Fecha final: " + fechaFin[0]);
            }
            tvInicio.setText("Fecha inicial: " + fechaIni[0]);
        }));

        tvFin.setOnClickListener(v -> elegirFecha(fechaFin[0], fecha -> {
            if (fecha.compareTo(fechaIni[0]) < 0) {
                Toast.makeText(this, "La fecha final no puede ser anterior a la inicial", Toast.LENGTH_SHORT).show();
                return;
            }
            fechaFin[0] = fecha;
            tvFin.setText("Fecha final: " + fechaFin[0]);
        }));

        TextView tvColorLbl = new TextView(this);
        tvColorLbl.setText("Color del evento:");
        tvColorLbl.setPadding(0, dp(10), 0, dp(6));
        form.addView(tvColorLbl);

        LinearLayout filaColores = new LinearLayout(this);
        filaColores.setOrientation(LinearLayout.HORIZONTAL);
        View[] muestras = new View[COLORES_EVENTO.length];

        for (int i = 0; i < COLORES_EVENTO.length; i++) {
            final int idx = i;
            View muestra = new View(this);
            LinearLayout.LayoutParams lpC = new LinearLayout.LayoutParams(dp(30), dp(30));
            lpC.setMarginEnd(dp(10));
            muestra.setLayoutParams(lpC);
            muestras[i] = muestra;
            aplicarEstiloMuestraColor(muestra, COLORES_EVENTO[i], i == 0);
            muestra.setOnClickListener(v -> {
                colorElegido[0] = COLORES_EVENTO[idx];
                for (int j = 0; j < muestras.length; j++) {
                    aplicarEstiloMuestraColor(muestras[j], COLORES_EVENTO[j], j == idx);
                }
            });
            filaColores.addView(muestra);
        }
        form.addView(filaColores);

        new AlertDialog.Builder(this)
                .setTitle("Nuevo evento personal")
                .setView(form)
                .setPositiveButton("Guardar", (d, w) -> {
                    String desc = etDesc.getText().toString().trim();
                    if (desc.isEmpty()) {
                        Toast.makeText(this, "Agrega una descripción para el evento", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    repositorio.guardarEventoCalendario(fechaIni[0], fechaFin[0], desc, colorElegido[0], ev -> {
                        Toast.makeText(this, "Evento guardado en el calendario", Toast.LENGTH_SHORT).show();
                        recargarDatosHome();
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private TextView crearCampoFechaDialogo(String texto) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        tv.setLayoutParams(lp);
        tv.setBackgroundResource(R.drawable.bg_campo_elevado);
        tv.setPadding(dp(12), dp(10), dp(12), dp(10));
        tv.setText(texto);
        tv.setTextColor(getResources().getColor(R.color.texto_principal, getTheme()));
        return tv;
    }

    private void aplicarEstiloMuestraColor(View vista, String hex, boolean seleccionado) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(Color.parseColor(hex));
        gd.setStroke(seleccionado ? dp(3) : dp(1), seleccionado ? Color.parseColor("#22303F") : Color.LTGRAY);
        vista.setBackground(gd);
    }

    private interface CallbackFecha {
        void alElegir(String fechaIso);
    }

    private void elegirFecha(String fechaInicialIso, CallbackFecha callback) {
        int[] partes = FechasCalendarioUtil.parsearFechaIso(fechaInicialIso);
        Calendar cal = Calendar.getInstance();
        int anioDef = partes != null ? partes[0] : cal.get(Calendar.YEAR);
        int mesDef = partes != null ? (partes[1] - 1) : cal.get(Calendar.MONTH);
        int diaDef = partes != null ? partes[2] : cal.get(Calendar.DAY_OF_MONTH);
        new DatePickerDialog(this, (view, anio, mes, dia) ->
                callback.alElegir(FechasCalendarioUtil.formatearFechaIso(anio, mes + 1, dia)),
                anioDef, mesDef, diaDef).show();
    }

    private int dp(int valor) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, valor, getResources().getDisplayMetrics()));
    }
}
