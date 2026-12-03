package com.example.proyecto_mobiles.modelo;

public class RegistroEmocional {
    public long idRegistro;
    public long idUsuario;
    public String estadoEmocional;
    public int intensidad;
    public String notaEmocion;
    public String cargaAcademica;
    public String reflexion;
    public String origen; // "Emotional Quiz Fast" o "Checking"
    public String fechaHora;
    public String idRemoto;
    public boolean sincronizado; // true cuando ya se sincronizó con el servidor
}
