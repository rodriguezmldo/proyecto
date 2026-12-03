package com.example.proyecto_mobiles.modelo;

public class ConsejoDiario {
    public long idConsejo;
    public String idRemoto; // Identificador en el servidor o "local_*" si es respaldo offline
    public String titulo;
    public String contenido;
    public String categoria;
    public String fechaActualizacion;
}
