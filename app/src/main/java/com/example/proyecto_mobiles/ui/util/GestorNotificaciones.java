package com.example.proyecto_mobiles.ui.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.proyecto_mobiles.R;
import com.example.proyecto_mobiles.ui.principal.NotificacionesActivity;

public final class GestorNotificaciones {

    private static final String ID_CANAL = "canal_bienestar_estudiantil";

    private GestorNotificaciones() {
    }

    // Crea el canal obligatorio en Android 8+ antes de emitir notificaciones
    public static void asegurarCanal(Context contexto) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    ID_CANAL,
                    "Bienestar Estudiantil",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            canal.setDescription("Recordatorios de actividades, respiración, eventos y consejos de bienestar.");
            NotificationManager manager = contexto.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(canal);
            }
        }
    }

    // Verifica permiso en Android 13+ y lanza la notificación usando el ícono monocromático de estado
    public static void mostrarNotificacionSistema(Context contexto, int id, String titulo, String mensaje) {
        asegurarCanal(contexto);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        Intent intent = new Intent(contexto, NotificacionesActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                contexto,
                id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(contexto, ID_CANAL)
                .setSmallIcon(R.drawable.ic_notificacion_estado)
                .setColor(ContextCompat.getColor(contexto, R.color.verde_menta))
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(mensaje))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(contexto).notify(id, builder.build());
    }
}
