package com.example.proyecto_mobiles.ui.ayuda;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;






public class MenuContactosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts_menu);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizMenuContactos));
        NavegacionUtil.configurarEncabezado(this, "Contactos", true);

        // Accesos directos a contactos personales, centros y líneas de emergencia
        findViewById(R.id.btnIrMisContactos).setOnClickListener(v -> abrir(MisContactosActivity.class));
        findViewById(R.id.btnIrCentroAyuda).setOnClickListener(v -> abrir(CentroAyudaActivity.class));
        findViewById(R.id.btnIrTelefonosAyuda).setOnClickListener(v -> abrir(TelefonosAyudaActivity.class));
    }

    private void abrir(Class<?> destino) {
        startActivity(new Intent(this, destino));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
