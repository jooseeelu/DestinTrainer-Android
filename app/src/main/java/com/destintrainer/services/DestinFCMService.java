package com.destintrainer.services;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.destintrainer.MainActivity;
import com.destintrainer.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.HashMap;
import java.util.Map;

public class DestinFCMService extends FirebaseMessagingService {

    private static final String CHANNEL_ID = "destintrainer_reservas";
    private static final String CHANNEL_NAME = "Nuevas Reservas";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        String titulo = "Nueva reserva";
        String cuerpo = "Tienes una nueva reserva pendiente";

        if (remoteMessage.getNotification() != null) {
            titulo = remoteMessage.getNotification().getTitle();
            cuerpo = remoteMessage.getNotification().getBody();
        } else if (remoteMessage.getData().size() > 0) {
            titulo = remoteMessage.getData().getOrDefault("title", titulo);
            cuerpo = remoteMessage.getData().getOrDefault("body", cuerpo);
        }

        mostrarNotificacion(titulo, cuerpo);
    }

    private void mostrarNotificacion(String titulo, String cuerpo) {
        NotificationManager manager = (NotificationManager)
                getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(titulo)
                .setContentText(cuerpo)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent);

        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        // Guardar token en Firestore para poder mandar notificaciones push
        Map<String, Object> datos = new HashMap<>();
        datos.put("token", token);
        datos.put("actualizadoEn", com.google.firebase.Timestamp.now());

        FirebaseFirestore.getInstance()
                .collection("fcm_tokens")
                .document(token.substring(0, 20)) // ID único basado en el token
                .set(datos)
                .addOnSuccessListener(v ->
                        android.util.Log.d("FCM", "Token guardado en Firestore"))
                .addOnFailureListener(e ->
                        android.util.Log.e("FCM", "Error guardando token: " + e.getMessage()));
    }
}