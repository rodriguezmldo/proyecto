package com.example.proyecto_mobiles.ui.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class FechasCalendarioUtil {

    private static final int[] TABLA_SAKAMOTO = {0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4};

    private FechasCalendarioUtil() {
    }

    public static boolean esAnioBisiesto(int anio) {
        return (anio % 4 == 0 && anio % 100 != 0) || (anio % 400 == 0);
    }

    public static int diasEnMes(int anio, int mesUnoADoce) {
        switch (mesUnoADoce) {
            case 2:
                return esAnioBisiesto(anio) ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }

    // Día de la semana (0 = Lunes .. 6 = Domingo) sin depender de zona horaria ni idioma
    public static int diaSemanaLunesCero(int anio, int mesUnoADoce, int dia) {
        int y = anio;
        if (mesUnoADoce < 3) {
            y -= 1;
        }
        int domingoCero = (y + y / 4 - y / 100 + y / 400 + TABLA_SAKAMOTO[mesUnoADoce - 1] + dia) % 7;
        return (domingoCero + 6) % 7;
    }

    public static String formatearFechaIso(int anio, int mesUnoADoce, int dia) {
        return String.format(Locale.US, "%04d-%02d-%02d", anio, mesUnoADoce, dia);
    }

    public static boolean esFechaIsoValida(String fechaIso) {
        int[] partes = parsearFechaIso(fechaIso);
        if (partes == null) return false;
        int anio = partes[0];
        int mes = partes[1];
        int dia = partes[2];
        return mes >= 1 && mes <= 12 && dia >= 1 && dia <= diasEnMes(anio, mes);
    }

    public static int[] parsearFechaIso(String fechaIso) {
        if (fechaIso == null || fechaIso.length() != 10
                || fechaIso.charAt(4) != '-' || fechaIso.charAt(7) != '-') {
            return null;
        }
        try {
            int anio = Integer.parseInt(fechaIso.substring(0, 4));
            int mes = Integer.parseInt(fechaIso.substring(5, 7));
            int dia = Integer.parseInt(fechaIso.substring(8, 10));
            return new int[]{anio, mes, dia};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static boolean estaEnRangoInclusivo(String fechaIso, String inicioIso, String finIso) {
        if (!esFechaIsoValida(fechaIso) || !esFechaIsoValida(inicioIso) || !esFechaIsoValida(finIso)) {
            return false;
        }
        return fechaIso.compareTo(inicioIso) >= 0 && fechaIso.compareTo(finIso) <= 0;
    }

    public static String fechaHoyIso() {
        Calendar c = Calendar.getInstance();
        return formatearFechaIso(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static String fechaHoraActualLocal() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    public static String extraerSoloFecha(String fechaHora) {
        if (fechaHora == null || fechaHora.length() < 10) return "";
        String candidato = fechaHora.substring(0, 10);
        return esFechaIsoValida(candidato) ? candidato : "";
    }
}
