package com.example.chromapulse;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/** One reusable function for in-app alerts: NotificationHelper.show(context, title, text) */
public class NotificationHelper {

    private static final String CHANNEL_ID = "chroma_alerts";

    @SuppressLint("MissingPermission")
    public static void show(Context context, String title, String text) {
        Context app = context.getApplicationContext();

        // Android 13+ needs the user's permission
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                app, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Android 8+ needs a notification channel
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Chroma Pulse alerts", NotificationManager.IMPORTANCE_DEFAULT);
            app.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(app, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.star_on)
                .setContentTitle(title)
                .setContentText(text)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat.from(app)
                .notify((int) System.currentTimeMillis(), builder.build());
    }
}