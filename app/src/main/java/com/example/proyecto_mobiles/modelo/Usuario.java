package com.example.proyecto_mobiles.modelo;

public class Usuario {
    public long idUsuario;
    public String nombre;
    public String nombreUsuario;
    public String correo;
    public String fechaNacimiento; // Formato ISO: AAAA-MM-DD
    public String telefono;
    public String direccion;
    public String institucion;
    public String contrasena;
    public boolean sesionActiva;
    public boolean notificacionesActivas;
    public boolean permisoNotifPreguntado;
    public String fechaRegistro;

    // Define si el perfil ya tiene completos los campos obligatorios (incluye teléfono e institución)
    public boolean estaPerfilCompleto() {
        return !estaVacio(nombre)
                && !estaVacio(correo)
                && !estaVacio(fechaNacimiento)
                && !estaVacio(telefono)
                && !estaVacio(institucion);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
