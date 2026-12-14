/*
 * Copyright (C) 2026 Dmitry Cherednichenko (dmitrcher)
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by dmitrcher, 2026-12-01.
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-11-30.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;

import androidx.annotation.Nullable;

import java.util.UUID;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/** User-controlled pauses for resumable Stream playlist downloads. */
final class PlaylistPause {
    private static final String ACTION = "app.morphe.music.downloads.PLAYLIST_CONTROL";
    private static final String PREFS = "rvx_playlist_pauses";
    private static final String NOTIFICATION_TAG = "rvx.paused.";
    private static final int NOTIFICATION_ID = 1;
    /** Where the broadcast must come from: the private token is the only check on Android before 13. */
    private static final String TOKEN = UUID.randomUUID().toString();
    private static final String GROUP = "app.morphe.music.downloads.PLAYLIST_NOTIFICATIONS";
    private static boolean registered;

    private PlaylistPause() {}

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static boolean isPaused(String id) {
        return preferences(Utils.getContext()).contains(id);
    }

    static boolean blocksAutomaticResume(String id) {
        Context context = Utils.getContext();
        String title = preferences(context).getString(id, null);
        if (title == null) return false;

        showPaused(context, id, title);
        return true;
    }

    static void clear(String id) {
        Context context = Utils.getContext();
        var preferences = preferences(context);
        if (!preferences.contains(id)) return;

        preferences.edit().remove(id).apply();
        cancelNotification(context, id);
    }

    /** Forgets every pause, once all Stream downloads are deleted. */
    static void clearAll() {
        Context context = Utils.getContext();
        var preferences = preferences(context);
        for (String id : preferences.getAll().keySet()) cancelNotification(context, id);

        preferences.edit().clear().apply();
    }

    private static void cancelNotification(Context context, String id) {
        NotificationManager manager = LocalDownloadManager.notificationManager(context);
        if (manager != null) manager.cancel(NOTIFICATION_TAG + id, NOTIFICATION_ID);
    }

    static Notification addPauseAction(Context context, Notification notification,
                                       String key, String title, int progress) {
        if (!key.startsWith("playlist:")) return notification;

        String id = key.substring("playlist:".length());
        if (!PlaylistDownloads.isStreamRunning(id)) return notification;

        // The button comes with the first progress. The group must not change when it does, or the card would jump.
        if (progress < 0) return unbundled(context, notification, null);

        return addAction(context, notification, id, title, false);
    }

    private static synchronized void register(Context context) {
        if (registered) return;

        Context app = context.getApplicationContext();
        IntentFilter filter = new IntentFilter(ACTION);
        filter.addDataScheme("rvx-playlist-control");
        BroadcastReceiver receiver = new Receiver();
        if (Build.VERSION.SDK_INT >= 33) {
            app.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            // The token is private on Android versions without RECEIVER_NOT_EXPORTED.
            app.registerReceiver(receiver, filter);
        }
        registered = true;
    }

    private static Notification addAction(Context context, Notification notification,
                                          String id, String title, boolean resume) {
        register(context);
        String operation = resume ? "resume" : "pause";
        Uri data = new Uri.Builder().scheme("rvx-playlist-control").authority(operation)
                .appendPath(id).build();
        Intent intent = new Intent(ACTION, data).setPackage(context.getPackageName())
                .putExtra("token", TOKEN).putExtra("title", title);
        PendingIntent button = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return unbundled(context, notification, new Notification.Action.Builder(null, label(resume), button).build());
    }

    /**
     * Gives the notification a group of its own. The system bundles the loose notifications of one app into a single
     * card, and the notifications inside a bundle show no buttons, so Pause and Resume could not be reached. A group
     * without a summary is shown as a plain card, and the system leaves it out of its bundle.
     */
    private static Notification unbundled(Context context, Notification notification,
                                          @Nullable Notification.Action action) {
        Notification.Builder builder = Notification.Builder.recoverBuilder(context, notification).setGroup(GROUP);
        if (action != null) builder.addAction(action);
        return builder.build();
    }

    private static String label(boolean resume) {
        return str(resume ? "morphe_music_downloads_resume" : "morphe_music_downloads_pause");
    }

    @SuppressLint("NotificationPermission")
    private static void showPaused(Context context, String id, String title) {
        NotificationManager manager = LocalDownloadManager.notificationManager(context);
        if (manager == null || !manager.areNotificationsEnabled()) return;

        String text = str("morphe_music_downloads_paused");
        Notification notification = LocalDownloadManager.buildDownloadNotification(context, title, -1, false, text);
        manager.notify(NOTIFICATION_TAG + id, NOTIFICATION_ID, addAction(context, notification, id, title, true));
    }

    private static void pause(Context context, String id, String title) {
        synchronized (PlaylistSync.MUTATION) {
            // A run that just finished its list has nothing left to pause.
            if (!PlaylistDownloads.isStreamRunning(id) || !DownloadedMarkers.hasPendingDownload(id)) return;

            // Only a saved pause keeps automatic resume away; without it the run keeps going.
            if (!preferences(context).edit().putString(id, title).commit()) {
                Logger.printWarn(() -> "PlaylistPause: could not remember the pause of " + id);
                return;
            }
            PlaylistDownloads.onPaused(id);
            showPaused(context, id, title);
        }
    }

    static final class Receiver extends BroadcastReceiver {
        @Override public void onReceive(Context context, Intent intent) {
            if (!TOKEN.equals(intent.getStringExtra("token")) || intent.getData() == null) return;

            Uri data = intent.getData();
            String id = data.getLastPathSegment();
            if (id == null) return;

            if ("pause".equals(data.getAuthority())) {
                String title = intent.getStringExtra("title");
                // Waiting for the mutation lock must not block the main thread, which delivers broadcasts.
                Utils.runOnBackgroundThread(() -> pause(context, id, title == null ? "YouTube Music" : title));
            } else if ("resume".equals(data.getAuthority()) && preferences(context).contains(id)) {
                if (PlaylistDownloads.isRunning(id) || !Utils.isInternetReachable()) {
                    Toast.makeText(context, str("morphe_music_downloads_resume_wait"), Toast.LENGTH_SHORT).show();
                    return;
                }
                PlaylistDownloads.resume(id);
            }
        }
    }
}
