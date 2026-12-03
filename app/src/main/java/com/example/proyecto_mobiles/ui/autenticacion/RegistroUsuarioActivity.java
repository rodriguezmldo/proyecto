package com.example.proyecto_mobiles.ui.autenticacion;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.modelo.Usuario;
import com.example.proyecto_mobiles.ui.principal.InicioActivity;
import com.example.proyecto_mobiles.ui.util.FormateadorFechaNacimiento;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

import java.util.Locale;

public class RegistroUsuarioActivity extends AppCompatActivity {







    private boolean passVisible = false;
    private boolean confirmarVisible = false;

    private final ActivityResultLauncher<String> lanzadorPermisoNotif =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    this::finalizarDecisionNotificaciones);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizRegistroUsuario));

        EditText etNombre = findViewById(R.id.etRegNombre);
        EditText etCorreo = findViewById(R.id.etRegCorreo);
        EditText etFecha = findViewById(R.id.etRegFechaNacimiento);
        ImageButton btnCalendario = findViewById(R.id.btnRegCalendario);
        EditText etContrasena = findViewById(R.id.etRegContrasena);
        ImageButton btnVerPass = findViewById(R.id.btnAlternarRegPass);
        EditText etConfirmar = findViewById(R.id.etRegConfirmar);
        ImageButton btnVerConfirmar = findViewById(R.id.btnAlternarRegConfirmar);
        Button btnRegistrar = findViewById(R.id.btnRegistrarUsuario);

        FormateadorFechaNacimiento.aplicarA(etFecha);
        btnCalendario.setOnClickListener(v -> mostrarSelectorFechaSincronizado(etFecha));

        btnVerPass.setOnClickListener(v -> {
            passVisible = !passVisible;
            aplicarVisibilidadContrasena(etContrasena, btnVerPass, passVisible);
        });
        btnVerConfirmar.setOnClickListener(v -> {
            confirmarVisible = !confirmarVisible;
            aplicarVisibilidadContrasena(etConfirmar, btnVerConfirmar, confirmarVisible);
        });

        btnRegistrar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String correo = etCorreo.getText().toString().trim();
            String fechaTexto = etFecha.getText().toString().trim();
            String contrasena = etContrasena.getText().toString();
            String confirmar = etConfirmar.getText().toString();

            if (nombre.isEmpty() || correo.isEmpty()) {
                Toast.makeText(this, "Completa tu nombre y correo para crear la cuenta", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!FormateadorFechaNacimiento.esFechaNacimientoValida(fechaTexto)) {
                etFecha.setError("Fecha inválida. Usa una fecha real en formato DD/MM/AAAA");
                Toast.makeText(this, "Ingresa una fecha de nacimiento válida (DD/MM/AAAA)", Toast.LENGTH_SHORT).show();
                return;
            }
            if (contrasena.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!contrasena.equals(confirmar)) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
                return;
            }

            // Guarda la fecha en formato ISO (AAAA-MM-DD)
            String fechaIso = FormateadorFechaNacimiento.convertirAFormatoIso(fechaTexto);

            Usuario nuevo = new Usuario();
            nuevo.nombre = nombre;
            nuevo.nombreUsuario = nombre.split("\\s+")[0].toLowerCase(Locale.ROOT);
            nuevo.correo = correo;
            nuevo.fechaNacimiento = fechaIso;
            nuevo.telefono = "";
            nuevo.institucion = "";
            nuevo.direccion = "";
            nuevo.contrasena = contrasena;

            RepositorioEmocional.obtenerInstancia(this).registrarUsuario(nuevo, id -> {
                if (id == 0) {
                    solicitarPermisoNotificacionesInicial();
                } else {
                    Toast.makeText(this, "No se pudo crear la cuenta. Verifica que el correo no esté registrado.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void aplicarVisibilidadContrasena(EditText campo, ImageButton boton, boolean visible) {
        int cursor = campo.getSelectionStart();
        campo.setTransformationMethod(visible
                ? HideReturnsTransformationMethod.getInstance()
                : PasswordTransformationMethod.getInstance());
        boton.setImageResource(visible ? R.drawable.ic_ojo_ocultar : R.drawable.ic_ojo_mostrar);
        if (cursor >= 0 && cursor <= campo.getText().length()) {
            campo.setSelection(cursor);
        }
    }

    // Sincroniza el calendario con la fecha escrita y actualiza el campo en DD/MM/AAAA
    private void mostrarSelectorFechaSincronizado(EditText destino) {
        int anioInicial = 2004;
        int mesInicial = 4; // Mayo (0-indexado)
        int diaInicial = 14;

        int[] partesActuales = FormateadorFechaNacimiento.parsearDdMmAaaa(destino.getText().toString().trim());
        if (partesActuales != null && FormateadorFechaNacimiento.esFechaNacimientoValida(destino.getText().toString().trim())) {
            diaInicial = partesActuales[0];
            mesInicial = partesActuales[1] - 1;
            anioInicial = partesActuales[2];
        }

        DatePickerDialog dialogo = new DatePickerDialog(
                this,
                (view, anio, mes, dia) -> {
                    String formateada = String.format(Locale.US, "%02d/%02d/%04d", dia, mes + 1, anio);
                    destino.setText(formateada);
                    destino.setError(null);
                    destino.setSelection(formateada.length());
                },
                anioInicial, mesInicial, diaInicial
        );
        dialogo.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialogo.show();
    }

    private void solicitarPermisoNotificacionesInicial() {
        new AlertDialog.Builder(this)
                .setTitle("¿Activar notificaciones?")
                .setMessage("Te enviaremos recordatorios breves de respiración, eventos personales de tu calendario, registro emocional y consejos de bienestar. Puedes cambiar esta preferencia después en Privacidad.")
                .setCancelable(false)
                .setPositiveButton("Activar", (d, w) -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                            && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                            != PackageManager.PERMISSION_GRANTED) {
                        lanzadorPermisoNotif.launch(Manifest.permission.POST_NOTIFICATIONS);
                    } else {
                        finalizarDecisionNotificaciones(true);
                    }
                })
                .setNegativeButton("Ahora no", (d, w) -> finalizarDecisionNotificaciones(false))
                .show();
    }

    private void finalizarDecisionNotificaciones(boolean activas) {
        RepositorioEmocional.obtenerInstancia(this).guardarDecisionNotificaciones(activas, ok -> {
            Toast.makeText(this, "Cuenta creada correctamente", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, InicioActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
