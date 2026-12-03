package com.example.proyecto_mobiles.ui.ayuda;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class TelefonosAyudaActivity extends AppCompatActivity {






    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_phones);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizTelefonosAyuda));
        NavegacionUtil.configurarEncabezado(this, "Teléfonos de ayuda", true);

        vincularLinea(R.id.btnLlamar911, "911 Emergencias", "911",
                "Línea nacional de atención a emergencias médicas, de seguridad y protección civil.");
        vincularLinea(R.id.btnLlamarBomberos, "Bomberos", "911",
                "Atención inmediata del cuerpo de bomberos y protección civil.");
        vincularLinea(R.id.btnLlamarPolicia, "Policía", "911",
                "Auxilio de seguridad pública y vigilancia escolar.");
        vincularLinea(R.id.btnLlamarCruzRoja, "Cruz Roja", "5553951111",
                "Servicios médicos de urgencia de Cruz Roja.");
        vincularLinea(R.id.btnLlamarAmbulancia, "Ambulancia", "911",
                "Solicitud de unidad médica de urgencias.");

        vincularLinea(R.id.btnLlamarPrevencion, "Prevención del suicidio", "8009112000",
                "Atención gratuita, confidencial y empática las 24 horas.");
        vincularLinea(R.id.btnLlamarOrientacion, "Orientación Psicológica", "5550250855",
                "Línea de orientación psicológica para la comunidad estudiantil.");
        vincularLinea(R.id.btnLlamarApoyoEmocional, "Apoyo emocional", "5555335533",
                "Acompañamiento emocional y contención inmediata.");
        vincularLinea(R.id.btnLlamarLineaVida, "Línea de la vida", "8009112000",
                "Línea de la Vida — apoyo en salud mental y crisis emocionales 24/7.");
    }

    // Asocia cada botón con un diálogo previo antes de abrir el marcador telefónico
    private void vincularLinea(int idVista, String titulo, String telefono, String info) {
        findViewById(idVista).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(titulo)
                        .setMessage(info + "\n\nNúmero directo: " + telefono)
                        .setPositiveButton("Llamar", (d, w) ->
                                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + telefono))))
                        .setNegativeButton("Cancelar", null)
                        .show()
        );
    }
}
