package com.example.proyecto_mobiles.ui.configuracion;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.autenticacion.InicioSesionActivity;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class CerrarSesionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logout);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizCerrarSesion));

        findViewById(R.id.btnCerrarSesionNo).setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Cierra la sesión en SQLite y limpia el historial de pantallas al volver al login
        findViewById(R.id.btnCerrarSesionSi).setOnClickListener(v ->
                RepositorioEmocional.obtenerInstancia(this).cerrarSesion(ok -> {
                    Toast.makeText(this, "Sesión finalizada de forma segura", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, InicioSesionActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                })
        );
    }
}
