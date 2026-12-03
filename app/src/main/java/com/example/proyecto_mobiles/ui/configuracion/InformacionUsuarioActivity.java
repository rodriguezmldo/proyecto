package com.example.proyecto_mobiles.ui.configuracion;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.datos.RepositorioEmocional;
import com.example.proyecto_mobiles.ui.util.FormateadorFechaNacimiento;
import com.example.proyecto_mobiles.ui.util.NavegacionUtil;

public class InformacionUsuarioActivity extends AppCompatActivity {

    private TextView tvNombre;
    private TextView tvCorreo;
    private TextView tvFecha;
    private TextView tvTelefono;
    private TextView tvInstitucion;
    private View tarjetaEstado;
    private TextView tvEstadoTitulo;
    private TextView tvEstadoDetalle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_info);
        NavegacionUtil.aplicarMargenesSistema(this, findViewById(R.id.raizInfoUsuario));
        NavegacionUtil.configurarEncabezado(this, "Información", true);

        tvNombre = findViewById(R.id.tvInfoNombre);
        tvCorreo = findViewById(R.id.tvInfoCorreo);
        tvFecha = findViewById(R.id.tvInfoFecha);
        tvTelefono = findViewById(R.id.tvInfoTelefono);
        tvInstitucion = findViewById(R.id.tvInfoInstitucion);
        tarjetaEstado = findViewById(R.id.tarjetaEstadoPerfil);
        tvEstadoTitulo = findViewById(R.id.tvEstadoPerfilTitulo);
        tvEstadoDetalle = findViewById(R.id.tvEstadoPerfilDetalle);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPerfil();
    }

    // Pantalla de solo consulta: muestra los datos actuales y si el perfil está completo
    private void cargarPerfil() {
        RepositorioEmocional.obtenerInstancia(this).obtenerUsuarioActivo(usuario -> {
            if (usuario == null) return;
            tvNombre.setText(valorODefecto(usuario.nombre));
            tvCorreo.setText(valorODefecto(usuario.correo));
            tvFecha.setText(valorODefecto(FormateadorFechaNacimiento.convertirIsoADdMmAaaa(usuario.fechaNacimiento)));
            tvTelefono.setText(valorODefecto(usuario.telefono));
            tvInstitucion.setText(valorODefecto(usuario.institucion));

            if (usuario.estaPerfilCompleto()) {
                tarjetaEstado.setBackgroundResource(R.drawable.bg_tarjeta_menta);
                tvEstadoTitulo.setText("Información completa");
                tvEstadoDetalle.setText("Todos tus datos requeridos están registrados. Para modificarlos accede a Privacidad.");
            } else {
                tarjetaEstado.setBackgroundResource(R.drawable.bg_tarjeta_melocoton);
                tvEstadoTitulo.setText("Falta información");
                tvEstadoDetalle.setText("Aún faltan campos por completar (Teléfono o Institución). Puedes actualizarlos desde Privacidad.");
            }
        });
    }

    private String valorODefecto(String valor) {
        return (valor == null || valor.trim().isEmpty()) ? "Sin registrar" : valor;
    }
}
