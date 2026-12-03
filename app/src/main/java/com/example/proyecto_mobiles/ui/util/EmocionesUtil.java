package com.example.proyecto_mobiles.ui.util;

import android.graphics.Color;

import com.example.proyecto_mobiles.R;

public final class EmocionesUtil {

    public static final String ALEGRIA = "Alegría";
    public static final String TRISTEZA = "Tristeza";
    public static final String ENOJO = "Enojo";
    public static final String ABURRIMIENTO = "Aburrimiento";
    public static final String ANSIEDAD = "Ansiedad";

    // Catálogo único de las 5 emociones usadas en Quiz Fast, Checking, historial y gráficas
    public static final String[] TODAS = {
            ALEGRIA, TRISTEZA, ENOJO, ABURRIMIENTO, ANSIEDAD
    };

    public static final int[] COLORES = {
            0xFFF4C430, // Alegría - Amarillo
            0xFF4A90E2, // Tristeza - Azul
            0xFFE04F4F, // Enojo - Rojo
            0xFF9AA5B1, // Aburrimiento - Gris
            0xFFF28C38  // Ansiedad - Naranja
    };

    private EmocionesUtil() {
    }

    public static int obtenerIndice(String emocion) {
        if (emocion == null) return -1;
        for (int i = 0; i < TODAS.length; i++) {
            if (TODAS[i].equalsIgnoreCase(emocion.trim())) {
                return i;
            }
        }
        return -1;
    }

    public static int obtenerColor(String emocion) {
        int idx = obtenerIndice(emocion);
        return idx >= 0 ? COLORES[idx] : 0xFF96B2DB;
    }

    // Devuelve el ícono vectorial correspondiente a cada emoción
    public static int obtenerIconoRes(String emocion) {
        if (ALEGRIA.equalsIgnoreCase(emocion)) return R.drawable.ic_emocion_alegria;
        if (TRISTEZA.equalsIgnoreCase(emocion)) return R.drawable.ic_emocion_tristeza;
        if (ENOJO.equalsIgnoreCase(emocion)) return R.drawable.ic_emocion_enojo;
        if (ABURRIMIENTO.equalsIgnoreCase(emocion)) return R.drawable.ic_emocion_aburrimiento;
        if (ANSIEDAD.equalsIgnoreCase(emocion)) return R.drawable.ic_emocion_ansiedad;
        return R.drawable.ic_emocion_alegria;
    }
}
