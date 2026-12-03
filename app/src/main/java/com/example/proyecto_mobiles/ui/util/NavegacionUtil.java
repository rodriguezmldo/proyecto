package com.example.proyecto_mobiles.ui.util;

import android.app.Activity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.proyecto_mobiles.R;

public final class NavegacionUtil {

    private NavegacionUtil() {
    }

    // Ajusta los márgenes edge-to-edge para que las barras del sistema no tapen la interfaz
    public static void aplicarMargenesSistema(Activity actividad, View vistaRaiz) {
        WindowCompat.enableEdgeToEdge(actividad.getWindow());
        ViewCompat.setOnApplyWindowInsetsListener(vistaRaiz, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });
    }

    // Configura título y botón de regreso compartido en los encabezados de cada pantalla
    public static void configurarEncabezado(Activity actividad, String titulo, boolean mostrarRegreso) {
        TextView tvTitulo = actividad.findViewById(R.id.tvEncabezadoTitulo);
        ImageButton btnRegresar = actividad.findViewById(R.id.btnEncabezadoRegresar);
        if (tvTitulo != null) {
            tvTitulo.setText(titulo);
        }
        if (btnRegresar != null) {
            btnRegresar.setVisibility(mostrarRegreso ? View.VISIBLE : View.GONE);
            if (mostrarRegreso) {
                btnRegresar.setOnClickListener(v -> {
                    actividad.finish();
                    actividad.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                });
            }
        }
    }
}
