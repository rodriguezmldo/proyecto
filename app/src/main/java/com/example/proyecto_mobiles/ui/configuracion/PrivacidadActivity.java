package com.example.proyecto_mobiles.ui.configuracion;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.Usuario;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class PrivacidadActivity extends AppCompatActivity {

    private SwitchCompat switchNotificaciones;
    private TextView tvNombre;
    private TextView tvTelefono;
    private TextView tvInstitucion;
    private TextView tvDireccion;

    private Usuario usuarioActual;
    private RepositorioEmocional repositorio;
    private boolean cargandoSwitch = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_privacy);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizPrivacidad));
        NavegacionUtil.configurarEncabezado(this, "Privacidad", true);

        repositorio = RepositorioEmocional.obtenerInstancia(this);
        switchNotificaciones = findViewById(R.id.switchNotificacionesPrivacidad);
        tvNombre = findViewById(R.id.tvPrivNombre);
        tvTelefono = findViewById(R.id.tvPrivTelefono);
        tvInstitucion = findViewById(R.id.tvPrivInstitucion);
        tvDireccion = findViewById(R.id.tvPrivDireccion);

        repositorio.obtenerUsuarioActivo(usuario -> {
            usuarioActual = usuario;
            actualizarVista();
        });

        // Evita disparar actualizaciones al cargar el estado inicial del switch
        switchNotificaciones.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (cargandoSwitch || usuarioActual == null) return;
            usuarioActual.notificacionesActivas = isChecked;
            usuarioActual.permisoNotifPreguntado = true;
            repositorio.actualizarUsuario(usuarioActual, ok ->
                    Toast.makeText(this, isChecked ? "Notificaciones activadas" : "Notificaciones desactivadas",
                            Toast.LENGTH_SHORT).show());
        });

        findViewById(R.id.btnCambiarNombre).setOnClickListener(v ->
                mostrarDialogoEdicion("Actualizar nombre",
                        usuarioActual != null ? usuarioActual.nombre : "",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS,
                        nuevo -> {
                            if (usuarioActual != null) {
                                usuarioActual.nombre = nuevo;
                                guardarYRefrescar("Nombre actualizado");
                            }
                        }));

        findViewById(R.id.btnCambiarTelefono).setOnClickListener(v ->
                mostrarDialogoEdicion("Actualizar teléfono",
                        usuarioActual != null ? usuarioActual.telefono : "",
                        InputType.TYPE_CLASS_PHONE,
                        nuevo -> {
                            if (usuarioActual != null) {
                                usuarioActual.telefono = nuevo;
                                guardarYRefrescar("Teléfono actualizado");
                            }
                        }));

        findViewById(R.id.btnCambiarInstitucion).setOnClickListener(v ->
                mostrarDialogoEdicion("Actualizar institución",
                        usuarioActual != null ? usuarioActual.institucion : "",
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS,
                        nueva -> {
                            if (usuarioActual != null) {
                                usuarioActual.institucion = nueva;
                                guardarYRefrescar("Institución actualizada");
                            }
                        }));

        findViewById(R.id.btnCambiarContrasena).setOnClickListener(v -> mostrarDialogoClave());

        findViewById(R.id.btnCambiarDireccion).setOnClickListener(v ->
                mostrarDialogoEdicion("Actualizar dirección",
                        usuarioActual != null ? usuarioActual.direccion : "",
                        InputType.TYPE_CLASS_TEXT,
                        nueva -> {
                            if (usuarioActual != null) {
                                usuarioActual.direccion = nueva;
                                guardarYRefrescar("Dirección actualizada");
                            }
                        }));

        View.OnClickListener abrirTerminos = v -> {
            startActivity(new Intent(this, TerminosCondicionesActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        };
        findViewById(R.id.tvPrivTerminos).setOnClickListener(abrirTerminos);
        findViewById(R.id.btnVerTerminos).setOnClickListener(abrirTerminos);
    }

    private void guardarYRefrescar(String mensaje) {
        repositorio.actualizarUsuario(usuarioActual, ok -> {
            actualizarVista();
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        });
    }

    private void actualizarVista() {
        if (usuarioActual == null) return;
        cargandoSwitch = true;
        switchNotificaciones.setChecked(usuarioActual.notificacionesActivas);
        cargandoSwitch = false;

        tvNombre.setText(valorOCampoPendiente(usuarioActual.nombre));
        // Oculta parcialmente teléfono y dirección por privacidad en pantalla
        if (usuarioActual.telefono != null && usuarioActual.telefono.trim().length() >= 4) {
            String t = usuarioActual.telefono.trim();
            tvTelefono.setText("••• ••• " + t.substring(t.length() - 4));
        } else {
            tvTelefono.setText("Pendiente de registrar");
        }
        tvInstitucion.setText(valorOCampoPendiente(usuarioActual.institucion));
        tvDireccion.setText((usuarioActual.direccion == null || usuarioActual.direccion.trim().isEmpty())
                ? "Sin dirección registrada" : "Protegida (solo titular)");
    }

    private String valorOCampoPendiente(String valor) {
        return (valor == null || valor.trim().isEmpty()) ? "Pendiente de registrar" : valor;
    }

    private interface AlGuardarValor {
        void alGuardar(String valor);
    }

    private void mostrarDialogoClave() {
        EditText entrada = new EditText(this);
        entrada.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        entrada.setHint("Nueva contraseña (mínimo 6 caracteres)");
        int pad = Math.round(getResources().getDisplayMetrics().density * 18);
        entrada.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(this)
                .setTitle("Actualizar contraseña")
                .setView(entrada)
                .setPositiveButton("Guardar", (d, w) -> {
                    String nuevaContrasena = entrada.getText().toString();
                    if (nuevaContrasena.length() < 6) {
                        Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (usuarioActual != null) {
                        usuarioActual.contrasena = nuevaContrasena;
                        guardarYRefrescar("Contraseña actualizada de forma segura");
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoEdicion(String titulo, String inicial, int tipoEntrada, AlGuardarValor callback) {
        EditText entrada = new EditText(this);
        entrada.setInputType(tipoEntrada);
        entrada.setText(inicial);
        int pad = Math.round(getResources().getDisplayMetrics().density * 18);
        entrada.setPadding(pad, pad, pad, pad);

        new AlertDialog.Builder(this)
                .setTitle(titulo)
                .setView(entrada)
                .setPositiveButton("Guardar", (d, w) -> {
                    String val = entrada.getText().toString().trim();
                    if (!val.isEmpty()) {
                        callback.alGuardar(val);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
