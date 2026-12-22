/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6700
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.lyrics;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * The silent progress notification of the lyrics that are saved for downloaded songs. It uses the system's own
 * download icons, and simply does not show when the app may not post notifications.
 */
final class DownloadLyricsNotification {

    private static final String CHANNEL_ID = "morphe_download_lyrics";
    private static final int NOTIFICATION_ID = 0x6D6C_7972; // "mlyr"

    private static volatile boolean channelCreated;

    private DownloadLyricsNotification() {
    }

    static void showProgress(int processed, int total) {
        if (total <= 0) {
            return;
        }
        post(true, android.R.drawable.stat_sys_download,
                str("morphe_music_lyrics_download_notif_progress", processed, total), total,
                Math.min(processed, total));
    }

    static void showComplete(int saved, int total) {
        if (total <= 0) {
            cancel();
            return;
        }
        post(false, android.R.drawable.stat_sys_download_done,
                str("morphe_music_lyrics_download_notif_done", saved, total), 0, 0);
    }

    static void cancel() {
        try {
            NotificationManager manager = manager();
            if (manager != null) {
                manager.cancel(NOTIFICATION_ID);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not cancel the downloaded lyrics notification", ex);
        }
    }

    /** An ongoing notification shows progress up to {@code max}; a finished one can be swiped away. */
    private static void post(boolean ongoing, int smallIcon, String text, int max, int progress) {
        try {
            NotificationManager manager = manager();
            if (manager == null) {
                return;
            }
            ensureChannel(manager);
            manager.notify(NOTIFICATION_ID, new Notification.Builder(Utils.getContext(), CHANNEL_ID)
                    .setSmallIcon(smallIcon)
                    .setContentTitle(str("morphe_music_lyrics_download_notif_title"))
                    .setContentText(text)
                    .setProgress(max, progress, false)
                    .setOngoing(ongoing)
                    .setAutoCancel(!ongoing)
                    .setOnlyAlertOnce(true)
                    .build());
        } catch (SecurityException ex) {
            Logger.printDebug(() -> "No permission to show the downloaded lyrics notification", ex);
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not show the downloaded lyrics notification", ex);
        }
    }

    @Nullable
    private static NotificationManager manager() {
        Context context = Utils.getContext();
        if (context == null) {
            return null;
        }
        return (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

    private static void ensureChannel(NotificationManager manager) {
        if (channelCreated) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                str("morphe_music_lyrics_download_notif_title"), NotificationManager.IMPORTANCE_LOW);
        channel.setShowBadge(false);
        channel.setSound(null, null);
        channel.enableVibration(false);
        manager.createNotificationChannel(channel);
        channelCreated = true;
    }
}
