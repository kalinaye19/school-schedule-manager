package com.example.schoolschedulemanager.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.example.schoolschedulemanager.MainActivity;
import com.example.schoolschedulemanager.database.AppDatabase;
import com.example.schoolschedulemanager.database.entity.NotificationItem;
import java.util.concurrent.Executors;

public class NotificationReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "class_alarm_channel_v2";
    private static final String TAG = "NotificationReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive triggered!");
        String courseName = intent.getStringExtra("courseName");
        String username = intent.getStringExtra("username");
        if (courseName == null) courseName = "Upcoming Class";
        
        Log.d(TAG, "Course: " + courseName + ", User: " + username);
        
        String title = "Class Reminder!";
        String message = courseName + " is starting soon.";

        // Save to Database History
        saveToHistory(context, title, message, username);

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager == null) {
            Log.e(TAG, "NotificationManager is null!");
            return;
        }

        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (alarmSound == null) {
            alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Log.d(TAG, "Creating Notification Channel");
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Class Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.enableLights(true);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 500, 500, 500});
            
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build();
            channel.setSound(alarmSound, audioAttributes);

            notificationManager.createNotificationChannel(channel);
        }

        Intent mainIntent = new Intent(context, MainActivity.class);
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                (int) System.currentTimeMillis(),
                mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Log.d(TAG, "Building notification");
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setSound(alarmSound)
                .setVibrate(new long[]{0, 500, 500, 500, 500})
                .setFullScreenIntent(pendingIntent, true)
                .setContentIntent(pendingIntent);

        Log.d(TAG, "Notifying...");
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void saveToHistory(Context context, String title, String msg, String username) {
        Executors.newSingleThreadExecutor().execute(() -> {
            com.example.schoolschedulemanager.database.entity.NotificationItem item = new NotificationItem(title, msg, System.currentTimeMillis());
            item.username = username;
            AppDatabase.getInstance(context).notificationDao().insert(item);
        });
    }
}
