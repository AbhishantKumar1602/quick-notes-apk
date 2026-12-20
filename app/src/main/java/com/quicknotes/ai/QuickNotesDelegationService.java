package com.quicknotes.ai;

import android.app.Notification;
import android.os.Build;

import com.google.androidbrowserhelper.trusted.DelegationService;

/**
 * Strips the web origin subText (www.hexova.blog) from TWA delegated notifications
 * so alerts appear cleanly as "Quick Notes".
 */
public class QuickNotesDelegationService extends DelegationService {

    @Override
    public boolean onNotifyNotificationWithChannel(
            String platformTag,
            int platformId,
            Notification notification,
            String channelName) {
        Notification cleaned = notification;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && notification != null) {
            try {
                cleaned = Notification.Builder.recoverBuilder(this, notification)
                        .setSubText(null)
                        .setSmallIcon(R.drawable.ic_notification_icon)
                        .build();
            } catch (Exception ignored) {
                cleaned = notification;
            }
        }
        return super.onNotifyNotificationWithChannel(platformTag, platformId, cleaned, channelName);
    }
}
