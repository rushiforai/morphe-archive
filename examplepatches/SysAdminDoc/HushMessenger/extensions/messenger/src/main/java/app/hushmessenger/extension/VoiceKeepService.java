package app.hushmessenger.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

/**
 * The media playback service a kept voice message plays under (#308). Android lets an app keep playing sound in the
 * background only from a foreground service like this, and its notification has Pause (or Play) and Stop. Stop lets the
 * clip reach its end, so Messenger's player winds it down the way it does when a clip finishes. The service checks once
 * a second and lets go as soon as the clip isn't playing and you didn't pause it here: it ended, you paused it from its
 * bubble, or another app took the sound.
 */
public final class VoiceKeepService extends Service {
    static final String CHANNEL = "hush_voice_keep";
    static final int NOTIFICATION = 0x48564b;
    static final String PAUSE = "app.hushmessenger.voice_keep.PAUSE";
    static final String PLAY = "app.hushmessenger.voice_keep.PLAY";
    static final String STOP = "app.hushmessenger.voice_keep.STOP";
    static final long CHECK_MS = 1000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable check = this::check;
    private boolean pausedHere;

    /** Starts the service for the clip VoiceKeep keeps. False when Android refuses it. */
    static boolean start(Context context) {
        try {
            Intent intent = new Intent(context, VoiceKeepService.class);
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent);
            else context.startService(intent);
            return true;
        } catch (RuntimeException refused) {
            // Android 12's refusal of a foreground service started from the background, among others.
            Settings.hookFailedPrivately(VoiceKeep.KEY, "Android didn't let the voice message keep playing", refused);
            return false;
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        VoiceKeep.Player player = VoiceKeep.kept;
        String action = intent == null ? null : intent.getAction();
        try {
            if (player == null) {
                show(null);
                finish();
                return START_NOT_STICKY;
            }
            if (STOP.equals(action)) {
                show(player);
                player.toEnd();
                finish();
                return START_NOT_STICKY;
            }
            if (PAUSE.equals(action)) {
                player.pause();
                pausedHere = true;
            } else if (PLAY.equals(action)) {
                player.start();
                pausedHere = false;
            }
            show(player);
            handler.removeCallbacks(check);
            handler.postDelayed(check, CHECK_MS);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(VoiceKeep.KEY, "The kept voice message stopped", error);
            finish();
        }
        return START_NOT_STICKY;
    }

    private void check() {
        VoiceKeep.Player player = VoiceKeep.kept;
        try {
            if (player == null || (!pausedHere && !player.playing())) {
                finish();
                return;
            }
            handler.postDelayed(check, CHECK_MS);
        } catch (Throwable error) {
            finish();
        }
    }

    /** Puts the notification up, which a foreground service must do even when it's about to stop. */
    private void show(VoiceKeep.Player player) {
        SettingsText text = new SettingsText(this);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26 && manager != null) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL, text.get("voice_keep_channel"), NotificationManager.IMPORTANCE_LOW));
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        builder.setSmallIcon(Icon.createWithResource("android", pausedHere ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play))
            .setContentTitle(text.get(pausedHere ? "voice_keep_now_paused" : "voice_keep_now_playing"))
            .setOngoing(!pausedHere).setShowWhen(false);
        if (player != null) {
            builder.addAction(action(pausedHere ? PLAY : PAUSE, pausedHere ? android.R.drawable.ic_media_play : android.R.drawable.ic_media_pause,
                text.get(pausedHere ? "voice_keep_play" : "voice_keep_pause")));
            builder.addAction(action(STOP, android.R.drawable.ic_menu_close_clear_cancel, text.get("voice_keep_stop")));
            builder.setStyle(new Notification.MediaStyle().setShowActionsInCompactView(0, 1));
        }
        Notification notification = builder.build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(NOTIFICATION, notification);
    }

    private Notification.Action action(String what, int icon, String label) {
        PendingIntent intent = PendingIntent.getService(this, what.hashCode(), new Intent(this, VoiceKeepService.class).setAction(what),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Action.Builder(Icon.createWithResource("android", icon), label, intent).build();
    }

    private void finish() {
        handler.removeCallbacks(check);
        VoiceKeep.kept = null;
        pausedHere = false;
        if (Build.VERSION.SDK_INT >= 24) stopForeground(STOP_FOREGROUND_REMOVE);
        else stopForeground(true);
        stopSelf();
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(check);
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
