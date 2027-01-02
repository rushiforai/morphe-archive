package dev.electroundead.gboardvoice.tts;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import dev.electroundead.gboardvoice.VoiceSettings;

/**
 * Compact silent notification displayed while Gboard ASR TTS is reading aloud
 * (especially useful when reading from websites/apps without opening the keyboard).
 * Offers 1-tap live speed cycling and a Stop button; auto-cancels when speech completes.
 */
public final class TtsNotificationHelper {
    public static final String CHANNEL_ID = "gboard_asr_tts_playback";
    public static final int NOTIFICATION_ID = 49107;
    private static final int REQ_STOP = 49101;
    private static final int REQ_SPEED_DOWN = 49102;
    private static final int REQ_SPEED_UP = 49103;
    private static final int REQ_SPEED_SHEET = 49104;

    private TtsNotificationHelper() {}

    /** Formats the notification title including engine name and optional multi-chunk progress. */
    public static String buildTitle(String engineLabel, int currentChunkOneBased, int totalChunks) {
        String base = "Озвучка";
        String eng = engineLabel != null ? engineLabel.trim() : "";
        StringBuilder sb = new StringBuilder(base);
        if (!eng.isEmpty()) {
            sb.append(" \u00b7 ").append(eng);
        }
        if (totalChunks > 1) {
            int clamped = Math.max(1, Math.min(currentChunkOneBased, totalChunks));
            sb.append(" (").append(clamped).append('/').append(totalChunks).append(')');
        }
        return sb.toString();
    }

    public static boolean canPostNotifications(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 33) return true;
        try {
            return context.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Notification buildNotification(Context context, int currentChunkOneBased, int totalChunks) {
        if (context == null) return null;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            NotificationManager nm = (NotificationManager) appCtx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                ensureChannel(nm);
            }

            String engineLabel = TtsBridge.activeEngineBadgeLabel(appCtx);
            String title = buildTitle(engineLabel, currentChunkOneBased, totalChunks);
            String speedLabel = TtsMiniPlayer.formatSpeedLabel(VoiceSettings.getTtsSpeechRatePercent(appCtx));
            String content = "Скорость " + speedLabel + " \u00b7 Нажмите для ползунка";

            PendingIntent stopPi = buildControlPendingIntent(appCtx, TtsControlReceiver.ACTION_STOP, REQ_STOP);
            PendingIntent speedDownPi = buildControlPendingIntent(appCtx, TtsControlReceiver.ACTION_SPEED_DOWN, REQ_SPEED_DOWN);
            PendingIntent speedUpPi = buildControlPendingIntent(appCtx, TtsControlReceiver.ACTION_SPEED_UP, REQ_SPEED_UP);
            PendingIntent sheetPi = buildSpeedSheetPendingIntent(appCtx);

            Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(appCtx, CHANNEL_ID)
                    : new Notification.Builder(appCtx);

            builder.setSmallIcon(resolveSmallIcon(appCtx))
                    .setContentTitle(title)
                    .setContentText(content)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setAutoCancel(false)
                    .setCategory(Notification.CATEGORY_TRANSPORT)
                    .setContentIntent(sheetPi)
                    .addAction(new Notification.Action.Builder(0, "\u2212 0.25\u00d7", speedDownPi).build())
                    .addAction(new Notification.Action.Builder(0, "+ 0.25\u00d7", speedUpPi).build())
                    .addAction(new Notification.Action.Builder(0, "\u25a0 Стоп", stopPi).build());

            if (Build.VERSION.SDK_INT >= 29) {
                builder.setAllowSystemGeneratedContextualActions(false);
            }

            return builder.build();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void showOrUpdate(Context context, int currentChunkOneBased, int totalChunks) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            NotificationManager nm = (NotificationManager) appCtx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            Notification notification = buildNotification(appCtx, currentChunkOneBased, totalChunks);
            if (notification != null) {
                nm.notify(NOTIFICATION_ID, notification);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void cancel(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            NotificationManager nm = (NotificationManager) appCtx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.cancel(NOTIFICATION_ID);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensureChannel(NotificationManager nm) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationChannel existing = nm.getNotificationChannel(CHANNEL_ID);
        if (existing != null) return;
        NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID,
                "Озвучка текста (TTS)",
                NotificationManager.IMPORTANCE_LOW);
        ch.setDescription("Компактный пульт управления (скорость и Стоп) во время озвучки текста.");
        ch.setSound(null, null);
        ch.enableVibration(false);
        ch.setShowBadge(false);
        nm.createNotificationChannel(ch);
    }

    private static PendingIntent buildSpeedSheetPendingIntent(Context appCtx) {
        Intent intent = new Intent(appCtx, TtsProcessTextActivity.class);
        intent.putExtra(TtsProcessTextActivity.EXTRA_SHOW_SPEED_SHEET, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getActivity(appCtx, REQ_SPEED_SHEET, intent, flags);
    }

    private static PendingIntent buildControlPendingIntent(Context appCtx, String action, int reqCode) {
        Intent intent = new Intent(appCtx, TtsControlReceiver.class);
        intent.setAction(action);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(appCtx, reqCode, intent, flags);
    }

    private static int resolveSmallIcon(Context appCtx) {
        try {
            int resId = appCtx.getResources().getIdentifier(
                    "gboard_tts_tile_icon", "drawable", appCtx.getPackageName());
            if (resId != 0) return resId;
        } catch (Throwable ignored) {
        }
        return android.R.drawable.ic_lock_silent_mode_off;
    }
}
