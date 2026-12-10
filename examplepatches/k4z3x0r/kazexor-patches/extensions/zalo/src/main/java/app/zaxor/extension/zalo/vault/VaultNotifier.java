/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.vault;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.List;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * The only two ZVault notifications: media less than 24 h from Zalo's deletion and still not backed
 * up, and the server failing (auth or connection) continuously for more than 6 h. Each fires once
 * per item / per failure run.
 */
final class VaultNotifier {
    private VaultNotifier() { }

    private static final String CHANNEL = "zaxor_zvault";
    /** User-facing name of the feature (ZVault in code). */
    static final String FEATURE_NAME = "Chat File Keeper";

    static String featureName(boolean vietnamese) {
        return vietnamese ? "Kho lưu tệp trò chuyện" : FEATURE_NAME;
    }
    private static final int ID_DEADLINE = 0x5a5601;
    private static final int ID_FAILURE = 0x5a5602;
    private static final long HOUR = 60L * 60 * 1000;
    private static final long DAY = 24 * HOUR;
    /** Zalo's defaults, used when its stored server values cannot be read: 14 days, 7 for large files. */
    static final int ROLLED_DAYS = 14;
    static final int LARGE_ROLLED_DAYS = 7;
    /** Zalo counts calendar days in UTC+7 ({@code m34.h}). */
    private static final long ZALO_TZ_OFFSET = 7 * HOUR;

    /**
     * Zalo's own rolled thresholds in days, as the server last sent them ({@code rolled_media_threshold},
     * {@code rolled_large_media_threshold}); the defaults when unknown.
     */
    static int thresholdDays(boolean large) {
        int fallback = large ? LARGE_ROLLED_DAYS : ROLLED_DAYS;
        try {
            int days = ZVaultBridge.rolledThresholdDays(
                large ? "ROLLED_LARGE_MEDIA_THRESHOLD_${UserID}" : "ROLLED_MEDIA_THRESHOLD_${UserID}", fallback);
            return days > 0 ? days : fallback;
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, VaultServices.TAG, "rolled threshold unavailable", failure);
            return fallback;
        }
    }

    /**
     * When Zalo starts treating media sent at {@code msgTs} as rolled, mirroring {@code m34.h}: day
     * numbers in UTC+7, and a message sent after midnight gets one extra day.
     */
    static long rolledDeadline(long msgTs, int days) {
        long shifted = msgTs + ZALO_TZ_OFFSET;
        long day = Math.floorDiv(shifted, DAY);
        int extra = Math.floorMod(shifted, DAY) > 0 ? 1 : 0;
        return (day + days + extra) * DAY - ZALO_TZ_OFFSET;
    }

    static void check(Context context, VaultStore store, long now) {
        try {
            int expiring = 0;
            List<VaultStore.Item> items = store.unfinished(500);
            int normalDays = -1;
            int largeDays = -1;
            for (VaultStore.Item item : items) {
                if (item.deadlineNotified) continue;
                boolean large = item.size >= VaultWorker.LARGE_FILE;
                if (large && largeDays < 0) largeDays = thresholdDays(true);
                if (!large && normalDays < 0) normalDays = thresholdDays(false);
                long deadline = rolledDeadline(item.msgTs, large ? largeDays : normalDays);
                if (now < deadline - DAY || now >= deadline) continue;
                store.markDeadlineNotified(item);
                expiring++;
            }
            boolean vietnamese = ZaloEnv.isVietnamese(Patch.CHAT_FILE_KEEPER, context);
            String title = featureName(vietnamese);
            if (expiring > 0) {
                notify(context, ID_DEADLINE, title, vietnamese
                    ? expiring + " tệp sẽ bị Zalo xóa trong 24 giờ tới nhưng chưa được sao lưu"
                    : expiring + " media item(s) will be deleted by Zalo within 24 h and are not backed up yet");
            }
            SharedPreferences prefs = VaultConfig.prefs(context);
            long failingSince = prefs.getLong(VaultConfig.FAILING_SINCE, 0);
            if (failingSince > 0 && now - failingSince > 6 * HOUR
                    && !prefs.getBoolean(VaultConfig.FAILURE_NOTIFIED, false)) {
                prefs.edit().putBoolean(VaultConfig.FAILURE_NOTIFIED, true).apply();
                String error = prefs.getString(VaultConfig.LAST_ERROR, "");
                notify(context, ID_FAILURE, title, (vietnamese
                    ? "Không kết nối được máy chủ sao lưu hơn 6 giờ"
                    : "The backup server has failed for more than 6 hours")
                    + (error == null || error.isEmpty() ? "" : " (" + error + ")"));
            }
        } catch (RuntimeException | LinkageError failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, VaultServices.TAG, "notification check failed", failure);
        }
    }

    private static void notify(Context context, int id, String title, String text) {
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= 26) {
            if (manager.getNotificationChannel(CHANNEL) == null) {
                manager.createNotificationChannel(new NotificationChannel(CHANNEL, title,
                    NotificationManager.IMPORTANCE_DEFAULT));
            }
            builder = new Notification.Builder(context, CHANNEL);
        } else {
            builder = new Notification.Builder(context);
        }
        builder.setSmallIcon(context.getApplicationInfo().icon)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(new Notification.BigTextStyle().bigText(text))
            .setAutoCancel(true);
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch != null) {
            builder.setContentIntent(PendingIntent.getActivity(context, id, launch,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        }
        manager.notify(id, builder.build());
    }
}
