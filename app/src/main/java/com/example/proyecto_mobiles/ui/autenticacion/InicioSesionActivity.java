package com.example.proyecto_mobiles.ui.autenticacion;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.principal.InicioActivity;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class InicioSesionActivity extends AppCompatActivity {

    private boolean contrasenaVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizInicioSesion));

        EditText etUsuario = findViewById(R.id.etUsuarioInicio);
        EditText etContrasena = findViewById(R.id.etContrasenaInicio);
        ImageButton btnAlternar = findViewById(R.id.btnAlternarContrasenaInicio);
        Button btnIniciar = findViewById(R.id.btnIniciarSesion);
        TextView tvRegistro = findViewById(R.id.tvIrARegistro);

        // Alterna visibilidad de la contraseña conservando la posición del cursor
        btnAlternar.setOnClickListener(v -> {
            contrasenaVisible = !contrasenaVisible;
            int cursor = etContrasena.getSelectionStart();
            etContrasena.setTransformationMethod(contrasenaVisible
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            btnAlternar.setImageResource(contrasenaVisible
                    ? R.drawable.ic_ojo_ocultar
                    : R.drawable.ic_ojo_mostrar);
            if (cursor >= 0 && cursor <= etContrasena.getText().length()) {
                etContrasena.setSelection(cursor);
            }
        });

        String texto = "¿No tienes cuenta? Regístrate";
        SpannableString span = new SpannableString(texto);
        span.setSpan(new UnderlineSpan(), 1, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int inicioReg = texto.indexOf("Regístrate");
        if (inicioReg >= 0) {
            span.setSpan(new ForegroundColorSpan(Color.parseColor("#5D81B6")),
                    inicioReg, texto.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        tvRegistro.setText(span);

        RepositorioEmocional repositorio = RepositorioEmocional.obtenerInstancia(this);

        // Valida usuario o correo contra la contraseña guardada en SQLite
        btnIniciar.setOnClickListener(v -> {
            String usuario = etUsuario.getText().toString().trim();
            String contrasenaOriginal = etContrasena.getText().toString();

            if (usuario.isEmpty()) {
                Toast.makeText(this, "Ingresa tu usuario o correo", Toast.LENGTH_SHORT).show();
                return;
            }
            if (contrasenaOriginal.isEmpty()) {
                Toast.makeText(this, "Ingresa tu contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            repositorio.iniciarSesion(usuario, contrasenaOriginal, encontrado -> {
                if (encontrado == null) {
                    Toast.makeText(this, "Usuario o contraseña incorrectos. Demo: estudiante / 12345678",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                Intent intent = new Intent(this, InicioActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
        });

        tvRegistro.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroUsuarioActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }
}
