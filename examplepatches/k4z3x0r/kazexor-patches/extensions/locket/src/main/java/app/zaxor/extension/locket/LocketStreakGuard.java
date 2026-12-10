/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStreakGuard.java
// Java / Android API 26+ / Offline Streak Analyzer & Local Non-Root Streak Guard Notification Reminder

package app.zaxor.extension.locket;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Computes active Locket posting streaks offline from indexed moments and delivers non-root
 * local evening notifications via {@link NotificationManager} when today's streak is still open.
 */
@SuppressWarnings("unused")
public final class LocketStreakGuard {

    private static final String CHANNEL_ID = "zaxor_streak_guard_v1";
    private static final int NOTIFICATION_ID = 0x5A5354; // "ZST"
    private static final int ALARM_REQUEST_CODE = 0x5A5355;
    private static final String PREF_LAST_NOTIFIED_DAY = "lp_streak_guard_last_day";
    private static final String PREF_LAST_SELF_POST_DAY = "lp_streak_guard_last_self_day";
    private static final String PREF_LAST_STREAK_DAYS = "lp_streak_guard_last_streak";

    public static final class StreakStatus {
        public final boolean postedToday;
        public final int currentStreakDays;
        public final int todayMomentsCount;

        public StreakStatus(boolean postedToday, int currentStreakDays, int todayMomentsCount) {
            this.postedToday = postedToday;
            this.currentStreakDays = currentStreakDays;
            this.todayMomentsCount = todayMomentsCount;
        }
    }

    private LocketStreakGuard() {
    }

    /** Computes current streak & today's activity purely offline from indexed moments (all moments if {@code ownAuthUid} is omitted). */
    public static StreakStatus computeStreakStatus(List<LocketBulkSaveManager.MomentItem> moments,
                                                   LocalDate today, ZoneId zone) {
        return computeStreakStatus(moments, today, zone, null);
    }

    /**
     * Computes the user's OWN posting streak strictly from moments authored by {@code ownAuthUid}
     * (when provided) so incoming friend posts never mask a missing self-post today.
     */
    public static StreakStatus computeStreakStatus(List<LocketBulkSaveManager.MomentItem> moments,
                                                   LocalDate today, ZoneId zone, String ownAuthUid) {
        if (moments == null || moments.isEmpty() || today == null) {
            return new StreakStatus(false, 0, 0);
        }
        String filterUid = ownAuthUid != null ? ownAuthUid.trim() : "";
        ZoneId z = zone != null ? zone : ZoneId.systemDefault();
        Set<LocalDate> activeDays = new HashSet<>();
        int todayCount = 0;
        for (LocketBulkSaveManager.MomentItem m : moments) {
            if (m == null || m.timestampMs <= 0L) {
                continue;
            }
            if (!filterUid.isEmpty() && !filterUid.equals(m.authorUid)) {
                continue;
            }
            LocalDate d = Instant.ofEpochMilli(m.timestampMs).atZone(z).toLocalDate();
            activeDays.add(d);
            if (d.equals(today)) {
                todayCount++;
            }
        }
        boolean postedToday = todayCount > 0;
        int streak = 0;
        LocalDate cursor = postedToday ? today : today.minusDays(1);
        while (activeDays.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return new StreakStatus(postedToday, streak, todayCount);
    }

    /** Computes updated streak count when the user posts a Moment today (pure-JVM helper). */
    static int computeNextStreakAfterSelfPost(String prevPostDay, int prevStreak, LocalDate today) {
        if (today == null) {
            return Math.max(1, prevStreak);
        }
        String todayKey = today.toString();
        String yesterdayKey = today.minusDays(1).toString();
        String normPrevDay = prevPostDay != null ? prevPostDay.trim() : "";
        int safePrev = Math.max(0, prevStreak);
        if (todayKey.equals(normPrevDay)) {
            return Math.max(1, safePrev);
        }
        if (yesterdayKey.equals(normPrevDay)) {
            return Math.max(1, safePrev) + 1;
        }
        return 1;
    }

    /** Persists today's local date and updates cached streak count whenever the user sends a Moment. */
    public static void recordSelfPostNow(Context context) {
        if (context == null) {
            return;
        }
        try {
            LocalDate today = LocalDate.now();
            String prevDay = LocketPatchesSettings.getExtraString(PREF_LAST_SELF_POST_DAY, "");
            int prevStreak = 0;
            try {
                prevStreak = Integer.parseInt(LocketPatchesSettings.getExtraString(PREF_LAST_STREAK_DAYS, "0"));
            } catch (NumberFormatException ignored) {
            }
            int nextStreak = computeNextStreakAfterSelfPost(prevDay, prevStreak, today);
            LocketPatchesSettings.setExtraString(context, PREF_LAST_SELF_POST_DAY, today.toString());
            LocketPatchesSettings.setExtraString(context, PREF_LAST_STREAK_DAYS, Integer.toString(nextStreak));
        } catch (Throwable ignored) {
        }
    }

    /** Syncs cached own-streak count and self-post day from freshly indexed JS moments. */
    public static void syncFromOwnMoments(Context context, List<LocketBulkSaveManager.MomentItem> moments, String authUid) {
        if (context == null || moments == null || moments.isEmpty()) {
            return;
        }
        try {
            LocalDate today = LocalDate.now();
            StreakStatus status = computeStreakStatus(moments, today, ZoneId.systemDefault(), authUid);
            int streakDays = status.currentStreakDays;
            String recordedDay = LocketPatchesSettings.getExtraString(PREF_LAST_SELF_POST_DAY, "");
            if (streakDays <= 0 && today.toString().equals(recordedDay)) {
                streakDays = 1;
            }
            LocketPatchesSettings.setExtraString(context, PREF_LAST_STREAK_DAYS, Integer.toString(streakDays));
            if (status.postedToday) {
                LocketPatchesSettings.setExtraString(context, PREF_LAST_SELF_POST_DAY, today.toString());
            }
            scheduleNextDailyReminder(context);
        } catch (Throwable ignored) {
        }
    }

    /** Schedules (or cancels) a non-exact background evening {@link AlarmManager} wake-up targeting {@link LocketStreakAlarmReceiver}. */
    public static void scheduleNextDailyReminder(Context context) {
        if (context == null) {
            return;
        }
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) {
                return;
            }
            Intent intent = new Intent(context.getApplicationContext(), LocketStreakAlarmReceiver.class);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
            PendingIntent pi = PendingIntent.getBroadcast(context.getApplicationContext(), ALARM_REQUEST_CODE, intent, flags);
            boolean active = !LocketPatchesSettings.isPaused()
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                    && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.STREAK_GUARD_ENABLED);
            if (!active) {
                am.cancel(pi);
                return;
            }
            int targetHour = Math.max(18, Math.min(23,
                    LocketPatchesSettings.getOptionInt(LocketPatchOption.STREAK_GUARD_HOUR)));
            ZoneId zone = ZoneId.systemDefault();
            ZonedDateTime now = ZonedDateTime.now(zone);
            ZonedDateTime next = now.withHour(targetHour).withMinute(5).withSecond(0).withNano(0);
            if (!next.isAfter(now)) {
                next = next.plusDays(1);
            }
            long triggerAtMs = next.toInstant().toEpochMilli();
            if (Build.VERSION.SDK_INT >= 23) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, triggerAtMs, pi);
            }
        } catch (Throwable t) {
            LocketPatchesLogger.debug("StreakGuard", "Alarm schedule skipped: " + t.getMessage());
        }
    }

    /** Invoked by {@link LocketStreakAlarmReceiver} even when Locket is closed in background. */
    static void onDailyAlarmTriggered(Context context) {
        if (context == null || LocketPatchesSettings.isPaused()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.STREAK_GUARD_ENABLED)) {
            scheduleNextDailyReminder(context);
            return;
        }
        LocalDate today = LocalDate.now();
        String todayKey = today.toString();
        String lastSelfDay = LocketPatchesSettings.getExtraString(PREF_LAST_SELF_POST_DAY, "");
        String lastNotifiedDay = LocketPatchesSettings.getExtraString(PREF_LAST_NOTIFIED_DAY, "");
        if (!todayKey.equals(lastSelfDay) && !todayKey.equals(lastNotifiedDay)) {
            int cachedStreak = 0;
            try {
                cachedStreak = Math.max(0, Integer.parseInt(
                        LocketPatchesSettings.getExtraString(PREF_LAST_STREAK_DAYS, "0").trim()));
            } catch (NumberFormatException ignored) {
            }
            if (postReminderNotification(context, cachedStreak, false)) {
                LocketPatchesSettings.setExtraString(context, PREF_LAST_NOTIFIED_DAY, todayKey);
            }
        }
        scheduleNextDailyReminder(context);
    }

    /** Called on app foreground; schedules background daily alarm & fires once per evening if own post is still missing today. */
    public static void checkAndNotifyIfDue(Context context) {
        if (context == null) {
            return;
        }
        scheduleNextDailyReminder(context);
        if (LocketPatchesSettings.isPaused()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES)
                || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.STREAK_GUARD_ENABLED)) {
            return;
        }
        LocalDate today = LocalDate.now();
        String todayKey = today.toString();
        String ownUid = LocketBulkSaveManager.getCurrentAuthUid();
        List<LocketBulkSaveManager.MomentItem> moments = LocketBulkSaveManager.getIndexedMomentsSnapshot();
        int streakDays = 0;
        boolean postedToday = todayKey.equals(LocketPatchesSettings.getExtraString(PREF_LAST_SELF_POST_DAY, ""));
        if (!moments.isEmpty() && ownUid != null && !ownUid.isEmpty()) {
            StreakStatus status = computeStreakStatus(moments, today, ZoneId.systemDefault(), ownUid);
            streakDays = status.currentStreakDays;
            LocketPatchesSettings.setExtraString(context, PREF_LAST_STREAK_DAYS, Integer.toString(streakDays));
            if (status.postedToday) {
                postedToday = true;
                LocketPatchesSettings.setExtraString(context, PREF_LAST_SELF_POST_DAY, todayKey);
            }
        } else {
            try {
                streakDays = Math.max(0, Integer.parseInt(
                        LocketPatchesSettings.getExtraString(PREF_LAST_STREAK_DAYS, "0").trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        int targetHour = LocketPatchesSettings.getOptionInt(LocketPatchOption.STREAK_GUARD_HOUR);
        if (LocalTime.now().getHour() < targetHour) {
            return;
        }
        if (todayKey.equals(LocketPatchesSettings.getExtraString(PREF_LAST_NOTIFIED_DAY, ""))) {
            return;
        }
        if (!postedToday) {
            if (postReminderNotification(context, streakDays, false)) {
                LocketPatchesSettings.setExtraString(context, PREF_LAST_NOTIFIED_DAY, todayKey);
            }
        }
    }

    /** Fires a real local notification immediately so the user can verify Streak Guard works on their phone. */
    public static boolean sendTestReminderNow(Context context, int currentStreakDays) {
        return postReminderNotification(context, currentStreakDays, true);
    }

    private static boolean postReminderNotification(Context context, int streakDays, boolean isTest) {
        if (context == null) {
            return false;
        }
        try {
            if (Build.VERSION.SDK_INT >= 33
                    && context.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                    != PackageManager.PERMISSION_GRANTED) {
                LocketPatchesLogger.warn("StreakGuard", "POST_NOTIFICATIONS permission not granted");
                return false;
            }
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel ch = new NotificationChannel(
                        CHANNEL_ID,
                        LocketI18n.tr("Nhắc giữ chuỗi lửa Locket", "Locket Streak Guard"),
                        NotificationManager.IMPORTANCE_HIGH
                );
                ch.setDescription(LocketI18n.tr(
                        "Thông báo cục bộ nhắc đăng Locket trước khi đứt chuỗi ngày",
                        "Local reminder before midnight to keep your Locket streak alive"
                ));
                nm.createNotificationChannel(ch);
            }

            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            PendingIntent pi = null;
            if (launch != null) {
                int piFlags = PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
                pi = PendingIntent.getActivity(context, NOTIFICATION_ID, launch, piFlags);
            }

            String title = isTest
                    ? LocketI18n.tr("🔥 Kiểm tra Nhắc Giữ Chuỗi Locket", "🔥 Locket Streak Guard Test")
                    : LocketI18n.tr("🔥 Sắp hết ngày! Đừng để đứt chuỗi Locket", "🔥 Don't break your Locket streak!");
            String body = streakDays > 0
                    ? LocketI18n.tr(
                            "Bạn đang giữ chuỗi " + streakDays + " ngày liên tiếp — bấm chụp 1 tấm ngay trước 00:00!",
                            "Your " + streakDays + "-day streak is waiting — snap a quick moment before midnight!")
                    : LocketI18n.tr(
                            "Hôm nay bạn chưa chụp Locket nào — mở camera bắt đầu chuỗi mới ngay!",
                            "You haven't posted a Locket today — open camera to start a new streak!");

            Notification.Builder b = Build.VERSION.SDK_INT >= 26
                    ? new Notification.Builder(context, CHANNEL_ID)
                    : new Notification.Builder(context);
            b.setSmallIcon(context.getApplicationInfo().icon)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setAutoCancel(true);
            if (pi != null) {
                b.setContentIntent(pi);
            }
            nm.notify(NOTIFICATION_ID, b.build());
            LocketPatchesLogger.info("StreakGuard", "Posted local streak reminder (test=" + isTest + ", streak=" + streakDays + ")");
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("StreakGuard", "Notification failed: " + t.getMessage());
            return false;
        }
    }
}
