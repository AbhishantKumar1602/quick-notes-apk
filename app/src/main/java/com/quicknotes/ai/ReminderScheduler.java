package com.quicknotes.ai;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

/**
 * Schedules native Android daily reminders at 11:00 AM and 9:00 PM
 * that fire even when the app is completely closed.
 */
public final class ReminderScheduler {

    public static final int REQ_MORNING = 1100;
    public static final int REQ_EVENING = 2100;
    public static final String EXTRA_SLOT = "reminder_slot";
    public static final String SLOT_MORNING = "morning";
    public static final String SLOT_EVENING = "evening";

    private ReminderScheduler() {}

    public static void scheduleDailyReminders(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        scheduleSlot(context, alarmManager, REQ_MORNING, SLOT_MORNING, 11, 0);
        scheduleSlot(context, alarmManager, REQ_EVENING, SLOT_EVENING, 21, 0);
    }

    private static void scheduleSlot(
            Context context,
            AlarmManager alarmManager,
            int requestCode,
            String slot,
            int hourOfDay,
            int minute) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra(EXTRA_SLOT, slot);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY,
                pendingIntent
        );
    }
}
