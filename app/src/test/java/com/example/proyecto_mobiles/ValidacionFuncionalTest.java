package com.example.proyecto_mobiles;

import com.example.proyecto_mobiles.modelo.Usuario;
import com.example.proyecto_mobiles.ui.util.EmocionesUtil;
import com.example.proyecto_mobiles.ui.util.FechasCalendarioUtil;
import com.example.proyecto_mobiles.ui.util.FormateadorFechaNacimiento;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ValidacionFuncionalTest {

    @Test
    public void calendarioCalculaBisiestosYColumnaDeSemanaCorrectamente() {
        assertTrue(FechasCalendarioUtil.esAnioBisiesto(2024));
        assertTrue(FechasCalendarioUtil.esAnioBisiesto(2000));
        assertFalse(FechasCalendarioUtil.esAnioBisiesto(2026));
        assertFalse(FechasCalendarioUtil.esAnioBisiesto(1900));

        assertEquals(29, FechasCalendarioUtil.diasEnMes(2024, 2));
        assertEquals(28, FechasCalendarioUtil.diasEnMes(2026, 2));

        assertEquals(1, FechasCalendarioUtil.diaSemanaLunesCero(2026, 12, 1));
        assertEquals(3, FechasCalendarioUtil.diaSemanaLunesCero(2024, 2, 29));
        assertEquals(6, FechasCalendarioUtil.diaSemanaLunesCero(2026, 3, 1));
    }

    @Test
    public void calendarioEvaluaRangosMultiDiaSinDesfase() {
        assertTrue(FechasCalendarioUtil.estaEnRangoInclusivo("2026-03-10", "2026-03-10", "2026-03-14"));
        assertTrue(FechasCalendarioUtil.estaEnRangoInclusivo("2026-03-12", "2026-03-10", "2026-03-14"));
        assertTrue(FechasCalendarioUtil.estaEnRangoInclusivo("2026-03-14", "2026-03-10", "2026-03-14"));
        assertFalse(FechasCalendarioUtil.estaEnRangoInclusivo("2026-03-09", "2026-03-10", "2026-03-14"));
        assertFalse(FechasCalendarioUtil.estaEnRangoInclusivo("2026-03-15", "2026-03-10", "2026-03-14"));
        assertFalse(FechasCalendarioUtil.esFechaIsoValida("2026-02-29"));
        assertTrue(FechasCalendarioUtil.esFechaIsoValida("2024-02-29"));
    }

    @Test
    public void formateadorFechaNacimientoAutoFormateaValidaYConvierteAIso() {
        assertEquals("23/12/2004", FormateadorFechaNacimiento.formatearDesdeDigitos("23122004"));
        // Límite de 8 dígitos reales sin contar diagonales
        assertEquals("23/12/2004", FormateadorFechaNacimiento.formatearDesdeDigitos("23/12/200499"));
        assertEquals("23/1", FormateadorFechaNacimiento.formatearDesdeDigitos("231"));

        // Validación de fechas reales e imposibles (incluyendo bisiestos)
        assertTrue(FormateadorFechaNacimiento.esFechaNacimientoValida("23/12/2004"));
        assertTrue(FormateadorFechaNacimiento.esFechaNacimientoValida("29/02/2004"));
        assertFalse(FormateadorFechaNacimiento.esFechaNacimientoValida("29/02/2005"));
        assertFalse(FormateadorFechaNacimiento.esFechaNacimientoValida("31/04/2004"));
        assertFalse(FormateadorFechaNacimiento.esFechaNacimientoValida("15/13/2004"));
        assertFalse(FormateadorFechaNacimiento.esFechaNacimientoValida("23/12/20"));

        // Conversión bidireccional DD/MM/AAAA <-> AAAA-MM-DD
        assertEquals("2004-12-23", FormateadorFechaNacimiento.convertirAFormatoIso("23/12/2004"));
        assertNull(FormateadorFechaNacimiento.convertirAFormatoIso("29/02/2005"));
        assertEquals("23/12/2004", FormateadorFechaNacimiento.convertirIsoADdMmAaaa("2004-12-23"));
    }

    @Test
    public void perfilDetectaCamposPendientesYCompletitud() {
        Usuario u = new Usuario();
        u.nombre = "Andrea";
        u.correo = "andrea@uni.edu.mx";
        u.fechaNacimiento = "2004-05-14";
        u.telefono = "";
        u.institucion = "";
        assertFalse(u.estaPerfilCompleto());

        u.telefono = "5512345678";
        assertFalse(u.estaPerfilCompleto());

        u.institucion = "Universidad Nacional";
        assertTrue(u.estaPerfilCompleto());
    }

    @Test
    public void sistemaDeEmocionesContieneExactamenteCincoEmocionesDefinitivas() {
        assertEquals(5, EmocionesUtil.TODAS.length);
        assertEquals(0, EmocionesUtil.obtenerIndice("Alegría"));
        assertEquals(1, EmocionesUtil.obtenerIndice("Tristeza"));
        assertEquals(2, EmocionesUtil.obtenerIndice("Enojo"));
        assertEquals(3, EmocionesUtil.obtenerIndice("Aburrimiento"));
        assertEquals(4, EmocionesUtil.obtenerIndice("Ansiedad"));
        assertEquals(-1, EmocionesUtil.obtenerIndice("Felicidad"));
    }
}
