/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.job.JobParameters;
import android.app.job.JobService;
import android.os.Build;

/** Stands in for Photos' call that puts a notification on its running backup job. */
@SuppressWarnings("unused")
public final class PhotosJobs {
    private PhotosJobs() {
    }

    public static void setNotification(JobService service, JobParameters params, int id, Notification notification,
            int policy) {
        if (Build.VERSION.SDK_INT < 34) return; // the method does not exist before Android 14
        try {
            NotificationManager manager = service.getSystemService(NotificationManager.class);
            String channel = notification.getChannelId();
            if (manager != null && channel != null && manager.getNotificationChannel(channel) == null) {
                // Android ends the whole app for a missing channel. Photos sets its own name on it later.
                manager.createNotificationChannel(new NotificationChannel(channel, "Backup",
                        NotificationManager.IMPORTANCE_LOW));
                LokiLog.note("photos job: made the missing notification channel " + channel);
            }
        } catch (Throwable error) {
            LokiLog.note("photos job: " + error);
        }
        service.setNotification(params, id, notification, policy);
    }
}
