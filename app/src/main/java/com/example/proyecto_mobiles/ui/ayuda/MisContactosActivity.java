package com.example.proyecto_mobiles.ui.ayuda;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.ContactoConfianza;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;





public class MisContactosActivity extends AppCompatActivity {

    private LinearLayout contenedorContactos;
    private RepositorioEmocional repositorio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_contacts);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizMisContactos));
        NavegacionUtil.configurarEncabezado(this, "Mis Contactos", true);

        repositorio = RepositorioEmocional.obtenerInstancia(this);
        contenedorContactos = findViewById(R.id.contenedorMisContactos);

        ImageButton btnAgregar = findViewById(R.id.btnEncabezadoAccion);
        btnAgregar.setVisibility(View.VISIBLE);
        btnAgregar.setImageResource(R.drawable.ic_agregar);
        btnAgregar.setContentDescription("Agregar contacto");
        btnAgregar.setOnClickListener(v -> mostrarDialogoContacto(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarContactos();
    }

    // Carga los contactos del usuario desde SQLite y construye cada fila
    private void cargarContactos() {
        repositorio.obtenerContactos(lista -> {
            contenedorContactos.removeAllViews();
            LayoutInflater inflador = LayoutInflater.from(this);

            for (ContactoConfianza contacto : lista) {
                View fila = inflador.inflate(R.layout.item_my_contact, contenedorContactos, false);
                TextView tvNombre = fila.findViewById(R.id.tvNombreContacto);
                TextView tvTelefono = fila.findViewById(R.id.tvTelefonoContacto);
                ImageButton btnMarcar = fila.findViewById(R.id.btnMarcarContacto);

                String titulo = (contacto.relacion != null && !contacto.relacion.isEmpty())
                        ? contacto.nombre + " (" + contacto.relacion + ")" : contacto.nombre;
                tvNombre.setText(titulo);
                tvTelefono.setText(contacto.telefono);

                btnMarcar.setOnClickListener(v -> marcarNumero(contacto.telefono));
                fila.setOnClickListener(v -> mostrarOpcionesContacto(contacto));

                contenedorContactos.addView(fila);
            }
        });
    }

    private void mostrarOpcionesContacto(ContactoConfianza contacto) {
        new AlertDialog.Builder(this)
                .setTitle(contacto.nombre)
                .setMessage("Teléfono: " + contacto.telefono
                        + "\nRelación: " + (contacto.relacion != null ? contacto.relacion : "Confianza"))
                .setPositiveButton("Llamar", (d, w) -> marcarNumero(contacto.telefono))
                .setNeutralButton("Editar", (d, w) -> mostrarDialogoContacto(contacto))
                .setNegativeButton("Eliminar", (d, w) ->
                        repositorio.eliminarContacto(contacto, ok -> {
                            Toast.makeText(this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
                            cargarContactos();
                        }))
                .show();
    }

    // Reutiliza el mismo diálogo para crear (existente == null) o editar un contacto
    private void mostrarDialogoContacto(ContactoConfianza existente) {
        LinearLayout formulario = new LinearLayout(this);
        formulario.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(getResources().getDisplayMetrics().density * 18);
        formulario.setPadding(pad, pad / 2, pad, pad / 2);

        EditText etNombre = new EditText(this);
        etNombre.setHint("Nombre del contacto");
        EditText etTelefono = new EditText(this);
        etTelefono.setHint("Teléfono");
        etTelefono.setInputType(InputType.TYPE_CLASS_PHONE);
        EditText etRelacion = new EditText(this);
        etRelacion.setHint("Relación (ej. Familia, Tutor, Amigo)");

        if (existente != null) {
            etNombre.setText(existente.nombre);
            etTelefono.setText(existente.telefono);
            etRelacion.setText(existente.relacion);
        }

        formulario.addView(etNombre);
        formulario.addView(etTelefono);
        formulario.addView(etRelacion);

        new AlertDialog.Builder(this)
                .setTitle(existente == null ? "Nuevo contacto de confianza" : "Editar contacto")
                .setView(formulario)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nom = etNombre.getText().toString().trim();
                    String tel = etTelefono.getText().toString().trim();
                    String rel = etRelacion.getText().toString().trim();
                    if (nom.isEmpty() || tel.isEmpty()) {
                        Toast.makeText(this, "Ingresa nombre y teléfono", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existente == null) {
                        repositorio.guardarContacto(nom, tel, rel, c -> {
                            Toast.makeText(this, "Contacto guardado (SQLite + Volley POST)", Toast.LENGTH_SHORT).show();
                            cargarContactos();
                        });
                    } else {
                        existente.nombre = nom;
                        existente.telefono = tel;
                        existente.relacion = rel;
                        repositorio.actualizarContacto(existente, ok -> {
                            Toast.makeText(this, "Contacto actualizado (SQLite + Volley PUT)", Toast.LENGTH_SHORT).show();
                            cargarContactos();
                        });
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void marcarNumero(String telefono) {
        String limpio = telefono.replaceAll("[^0-9+]", "");
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + limpio)));
    }
}
