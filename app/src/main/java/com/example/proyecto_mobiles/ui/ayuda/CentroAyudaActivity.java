package com.example.proyecto_mobiles.ui.ayuda;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;





public class CentroAyudaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_center);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizCentroAyuda));
        NavegacionUtil.configurarEncabezado(this, "Centro de ayuda", true);

        findViewById(R.id.tarjetaCentro1).setOnClickListener(v ->
                mostrarOpcionesCentro("Centro de Bienestar Emocional", "5556220123",
                        "Atención gratuita para manejo de estrés académico y acompañamiento estudiantil."));

        findViewById(R.id.tarjetaCentro2).setOnClickListener(v ->
                mostrarOpcionesCentro("Centro de intervención en crisis", "8009112000",
                        "Atención inmediata y confidencial las 24 horas ante episodios de ansiedad intensa."));

        findViewById(R.id.tarjetaCentro3).setOnClickListener(v ->
                mostrarOpcionesCentro("Centro de atención Psicológica", "5550250855",
                        "Orientación psicológica breve y canalización profesional para estudiantes."));
    }

    // Abre un diálogo informativo con acceso directo al marcador telefónico
    private void mostrarOpcionesCentro(String nombre, String telefono, String descripcion) {
        new AlertDialog.Builder(this)
                .setTitle(nombre)
                .setMessage(descripcion + "\n\nTeléfono: " + telefono)
                .setPositiveButton("Marcar", (d, w) ->
                        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telefono))))
                .setNegativeButton("Cerrar", null)
                .show();
    }
}
