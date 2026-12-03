package com.example.proyecto_mobiles.modelo;

public class ContactoConfianza {
    public long idContacto;
    public long idUsuario;
    public String nombre;
    public String telefono;
    public String relacion;
    public String idRemoto;
    public boolean sincronizado; // true cuando ya se envió por Volley
}
