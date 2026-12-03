package com.example.proyecto_mobiles.ui.util;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import java.util.Calendar;
import java.util.Locale;

public final class FormateadorFechaNacimiento {

    public static final int MAX_DIGITOS_FECHA = 8;

    private FormateadorFechaNacimiento() {
    }

    public static String extraerDigitos(CharSequence texto) {
        if (texto == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (Character.isDigit(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String formatearDesdeDigitos(String digitosCrudos) {
        String d = extraerDigitos(digitosCrudos);
        if (d.length() > MAX_DIGITOS_FECHA) {
            d = d.substring(0, MAX_DIGITOS_FECHA);
        }
        StringBuilder res = new StringBuilder();
        for (int i = 0; i < d.length(); i++) {
            res.append(d.charAt(i));
            if ((i == 1 || i == 3) && i < d.length() - 1) {
                res.append('/');
            }
        }
        return res.toString();
    }

    public static int calcularPosicionCursor(int digitosAntesCursor, String textoFormateado) {
        if (digitosAntesCursor <= 0 || textoFormateado == null || textoFormateado.isEmpty()) {
            return 0;
        }
        int vistos = 0;
        for (int i = 0; i < textoFormateado.length(); i++) {
            if (Character.isDigit(textoFormateado.charAt(i))) {
                vistos++;
                if (vistos == digitosAntesCursor) {
                    int pos = i + 1;
                    if (pos < textoFormateado.length() && textoFormateado.charAt(pos) == '/') {
                        pos++;
                    }
                    return pos;
                }
            }
        }
        return textoFormateado.length();
    }

    // Valida que la fecha DD/MM/AAAA exista en el calendario y no sea futura
    public static boolean esFechaNacimientoValida(String fechaDdMmAaaa) {
        int[] partes = parsearDdMmAaaa(fechaDdMmAaaa);
        if (partes == null) return false;
        int dia = partes[0];
        int mes = partes[1];
        int anio = partes[2];

        int anioActual = Calendar.getInstance().get(Calendar.YEAR);
        if (anio < 1920 || anio > anioActual) return false;
        if (mes < 1 || mes > 12) return false;
        int diasMes = FechasCalendarioUtil.diasEnMes(anio, mes);
        if (dia < 1 || dia > diasMes) return false;

        String fechaIso = FechasCalendarioUtil.formatearFechaIso(anio, mes, dia);
        return fechaIso.compareTo(FechasCalendarioUtil.fechaHoyIso()) <= 0;
    }

    public static int[] parsearDdMmAaaa(String fechaDdMmAaaa) {
        if (fechaDdMmAaaa == null || fechaDdMmAaaa.length() != 10
                || fechaDdMmAaaa.charAt(2) != '/' || fechaDdMmAaaa.charAt(5) != '/') {
            return null;
        }
        try {
            int dia = Integer.parseInt(fechaDdMmAaaa.substring(0, 2));
            int mes = Integer.parseInt(fechaDdMmAaaa.substring(3, 5));
            int anio = Integer.parseInt(fechaDdMmAaaa.substring(6, 10));
            return new int[]{dia, mes, anio};
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String convertirAFormatoIso(String fechaDdMmAaaa) {
        if (!esFechaNacimientoValida(fechaDdMmAaaa)) return null;
        int[] p = parsearDdMmAaaa(fechaDdMmAaaa);
        return FechasCalendarioUtil.formatearFechaIso(p[2], p[1], p[0]);
    }

    public static String convertirIsoADdMmAaaa(String fechaIso) {
        int[] p = FechasCalendarioUtil.parsearFechaIso(fechaIso);
        if (p == null) {
            return fechaIso != null ? fechaIso : "";
        }
        return String.format(Locale.US, "%02d/%02d/%04d", p[2], p[1], p[0]);
    }

    public static void aplicarA(EditText campo) {
        campo.addTextChangedListener(new TextWatcher() {
            private boolean actualizando = false;
            private int digitosAntesCursor = 0;
            private boolean borroDiagonal = false;
            private boolean escribiendoAdelante = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if (actualizando) return;
                String previo = s != null ? s.toString() : "";
                borroDiagonal = false;
                escribiendoAdelante = after > count;
                if (count > 0 && after == 0 && start + count <= previo.length()) {
                    String borrado = previo.substring(start, start + count);
                    if (extraerDigitos(borrado).isEmpty()) {
                        borroDiagonal = true;
                    }
                }
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (actualizando) return;
                int cursorActual = Math.max(0, Math.min(start + count, s.length()));
                digitosAntesCursor = contarDigitosHasta(s, cursorActual);
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (actualizando) return;
                actualizando = true;
                try {
                    String digitos = extraerDigitos(s);
                    // Si borra la diagonal '/', elimina el dígito anterior para no trabar el borrado
                    if (borroDiagonal && digitosAntesCursor > 0 && digitosAntesCursor <= digitos.length()) {
                        digitos = digitos.substring(0, digitosAntesCursor - 1)
                                + digitos.substring(digitosAntesCursor);
                        digitosAntesCursor--;
                    }
                    if (digitos.length() > MAX_DIGITOS_FECHA) {
                        digitos = digitos.substring(0, MAX_DIGITOS_FECHA);
                        if (digitosAntesCursor > MAX_DIGITOS_FECHA) {
                            digitosAntesCursor = MAX_DIGITOS_FECHA;
                        }
                    }

                    String formateado = formatearDesdeDigitos(digitos);
                    // Agrega '/' automáticamente al completar 2 o 4 dígitos
                    if (escribiendoAdelante && (digitos.length() == 2 || digitos.length() == 4)
                            && digitosAntesCursor == digitos.length()) {
                        formateado = formateado + "/";
                    }

                    if (!formateado.equals(s.toString())) {
                        s.replace(0, s.length(), formateado);
                    }
                    int posCursor = calcularPosicionCursor(digitosAntesCursor, formateado);
                    if (posCursor >= 0 && posCursor <= campo.getText().length()) {
                        campo.setSelection(posCursor);
                    }
                } finally {
                    actualizando = false;
                }
            }

            private int contarDigitosHasta(CharSequence seq, int limite) {
                int total = 0;
                int max = Math.min(limite, seq.length());
                for (int i = 0; i < max; i++) {
                    if (Character.isDigit(seq.charAt(i))) total++;
                }
                return total;
            }
        });
    }
}
