package com.example.proyecto_mobiles.ui.configuracion;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class TerminosCondicionesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizTerminos));
        // Encabezado solo con botón de regreso, ya que el título se muestra dentro del documento
        NavegacionUtil.configurarEncabezado(this, "", true);
    }
}
