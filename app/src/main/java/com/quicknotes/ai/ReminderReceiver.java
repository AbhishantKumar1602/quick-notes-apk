package com.quicknotes.ai;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Build;

/**
 * Posts clean, native Quick Notes notifications (zero website URL)
 * even when the app is completely closed in the background.
 */
public class ReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "quicknotes_daily_reminders";
    private static final String CHANNEL_NAME = "Daily Expense Reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Morning 11:00 AM and Evening 9:00 PM ledger check-ins");
            channel.enableLights(true);
            channel.setLightColor(Color.parseColor("#D97706"));
            nm.createNotificationChannel(channel);
        }

        String slot = intent != null ? intent.getStringExtra(ReminderScheduler.EXTRA_SLOT) : ReminderScheduler.SLOT_MORNING;
        boolean isEvening = ReminderScheduler.SLOT_EVENING.equals(slot);

        String title = isEvening ? "Evening Ledger Check 🌙" : "Morning Expense Check ☕";
        String body = isEvening
                ? "Did you pay for dinner, grocery or shopping today? Log your daily expenses in Quick Notes!"
                : "Subah ka koi kharcha kiya? (Chai, breakfast, cab ya recharge) Log it in Quick Notes!";
        int notifId = isEvening ? ReminderScheduler.REQ_EVENING : ReminderScheduler.REQ_MORNING;

        Intent openIntent = new Intent(context, QuickNotesLauncherActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(
                context,
                notifId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);

        Notification notification = builder
                .setSmallIcon(R.drawable.ic_notification_icon)
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher))
                .setColor(Color.parseColor("#D97706"))
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build();

        nm.notify(notifId, notification);
    }
}
