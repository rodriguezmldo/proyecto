package com.example.proyecto_mobiles.ui.configuracion;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.componentes.MenuCircularInferiorVista;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class ConfiguracionActivity extends AppCompatActivity {

    private MenuCircularInferiorVista menuCircular;
    private View puntoNotificacionInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizConfiguracion));
        NavegacionUtil.configurarEncabezado(this, "Configuración", true);

        puntoNotificacionInfo = findViewById(R.id.puntoNotificacionInfo);
        menuCircular = findViewById(R.id.menuCircularInferior);
        menuCircular.configurar(MenuCircularInferiorVista.PESTANA_CONFIGURACION, false);

        findViewById(R.id.btnConfigInformacion).setOnClickListener(v -> abrir(InformacionUsuarioActivity.class));
        findViewById(R.id.btnConfigPrivacidad).setOnClickListener(v -> abrir(PrivacidadActivity.class));
        findViewById(R.id.btnConfigCerrarSesion).setOnClickListener(v -> abrir(CerrarSesionActivity.class));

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
        // Muestra el punto rojo en "Información" mientras falten campos del perfil
        RepositorioEmocional.obtenerInstancia(this).estaPerfilCompleto(completo ->
                puntoNotificacionInfo.setVisibility(completo ? View.GONE : View.VISIBLE));
    }

    private void abrir(Class<?> destino) {
        startActivity(new Intent(this, destino));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
