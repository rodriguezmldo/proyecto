package com.example.proyecto_mobiles.modelo;

public class EvaluacionChecking {
    public long idEvaluacion;
    public long idUsuario;
    public String emocion;
    public String resumenResultado;
    public String respuestasMultiplesJson; // 5 preguntas de opción múltiple en JSON
    public String respuestasAbiertasJson;  // 5 preguntas abiertas en JSON
    public String fechaHora;
    public String idRemoto;
    public boolean sincronizado; // true cuando ya se sincronizó con el servidor
}
