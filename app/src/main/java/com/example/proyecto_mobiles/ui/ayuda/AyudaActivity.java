package com.example.proyecto_mobiles.ui.ayuda;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.ui.componentes.MenuCircularInferiorVista;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class AyudaActivity extends AppCompatActivity {

    public static final String EXTRA_MODO_CRISIS = "extra_modo_crisis";
    private View tvBannerCrisis;
    private MenuCircularInferiorVista menuCircular;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizAyuda));
        NavegacionUtil.configurarEncabezado(this, "Ayuda", true);

        tvBannerCrisis = findViewById(R.id.tvBannerCrisis);
        actualizarEstadoCrisis(getIntent());

        menuCircular = findViewById(R.id.menuCircularInferior);
        menuCircular.configurar(MenuCircularInferiorVista.PESTANA_NINGUNA, false);

        findViewById(R.id.btnAyudaRespiracion).setOnClickListener(v -> abrir(RespiracionActivity.class));
        findViewById(R.id.btnAyudaActividades).setOnClickListener(v -> abrir(EjerciciosActivity.class));
        findViewById(R.id.btnAyudaContactos).setOnClickListener(v -> abrir(MenuContactosActivity.class));

        // Si el menú circular está desplegado, el botón atrás solo lo cierra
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
        if (menuCircular != null) menuCircular.alReanudarPantalla();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        actualizarEstadoCrisis(intent);
    }

    // Muestra el aviso prioritario cuando se llega desde una alerta de crisis
    private void actualizarEstadoCrisis(Intent intent) {
        boolean modoCrisis = intent != null && intent.getBooleanExtra(EXTRA_MODO_CRISIS, false);
        tvBannerCrisis.setVisibility(modoCrisis ? View.VISIBLE : View.GONE);
    }

    private void abrir(Class<?> destino) {
        startActivity(new Intent(this, destino));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
