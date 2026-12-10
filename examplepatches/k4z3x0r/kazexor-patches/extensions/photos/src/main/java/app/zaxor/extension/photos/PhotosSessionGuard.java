/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSessionGuard.java
// Java / Android API 26+ / Offline Gallery Session Timer & Eye-Rest Reminder Guard

package app.zaxor.extension.photos;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PhotosSessionGuard {

    public static final String KEY_REMINDER_MIN = "photos_session_reminder_min";
    private static final String KEY_TODAY_DATE = "photos_session_today_date";
    private static final String KEY_TODAY_SEC = "photos_session_today_sec";
    private static final String KEY_TODAY_SESSIONS = "photos_session_today_count";

    private static volatile long sessionStartElapsedMs = 0L;
    private static volatile int lastAlertBucket = 0;

    private PhotosSessionGuard() {
    }

    public static int getReminderMinutes() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        int raw = sp != null ? sp.getInt(KEY_REMINDER_MIN, 30) : 30;
        return Math.max(5, Math.min(180, raw));
    }

    public static void setReminderMinutes(int minutes) {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            sp.edit().putInt(KEY_REMINDER_MIN, Math.max(5, Math.min(180, minutes))).apply();
        }
    }

    public static void onForegrounded(Context ctx) {
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_SESSION_TIMER)) return;
        sessionStartElapsedMs = SystemClock.elapsedRealtime();
        lastAlertBucket = 0;
        rolloverDayIfNeeded();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            int count = sp.getInt(KEY_TODAY_SESSIONS, 0) + 1;
            sp.edit().putInt(KEY_TODAY_SESSIONS, count).apply();
        }
        PhotosHooks.recordHit("viewer_session_timer");
    }

    public static void checkEyeRestReminder(Context ctx) {
        if (ctx == null || !PhotosSettings.isFeatureActive(PhotosPatchFeature.VIEWER_SESSION_TIMER)) return;
        long start = sessionStartElapsedMs;
        if (start <= 0L) {
            sessionStartElapsedMs = SystemClock.elapsedRealtime();
            return;
        }
        long elapsedMin = (SystemClock.elapsedRealtime() - start) / 60_000L;
        int interval = getReminderMinutes();
        int bucket = (int) (elapsedMin / interval);
        if (bucket > 0 && bucket > lastAlertBucket) {
            lastAlertBucket = bucket;
            try {
                String msg = PhotosI18n.t(
                        "Photos X0R Eye-Rest: " + elapsedMin + " min in gallery — look away for 20s",
                        "Nhắc nghỉ mắt Photos X0R: đã xem ảnh " + elapsedMin + " phút — hãy thư giãn mắt 20 giây");
                Toast.makeText(ctx.getApplicationContext(), msg, Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onBackgrounded() {
        long start = sessionStartElapsedMs;
        sessionStartElapsedMs = 0L;
        lastAlertBucket = 0;
        if (start <= 0L) return;
        long elapsedSec = Math.max(0L, (SystemClock.elapsedRealtime() - start) / 1000L);
        if (elapsedSec <= 0L) return;
        rolloverDayIfNeeded();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp != null) {
            long prev = sp.getLong(KEY_TODAY_SEC, 0L);
            sp.edit().putLong(KEY_TODAY_SEC, prev + elapsedSec).apply();
        }
    }

    public static long getTodayMinutes() {
        rolloverDayIfNeeded();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        long sec = sp != null ? sp.getLong(KEY_TODAY_SEC, 0L) : 0L;
        return sec / 60L;
    }

    public static int getTodaySessionCount() {
        rolloverDayIfNeeded();
        SharedPreferences sp = PhotosSettings.rawPrefs();
        return sp != null ? sp.getInt(KEY_TODAY_SESSIONS, 0) : 0;
    }

    public static void resetForTesting() {
        sessionStartElapsedMs = 0L;
        lastAlertBucket = 0;
    }

    private static void rolloverDayIfNeeded() {
        SharedPreferences sp = PhotosSettings.rawPrefs();
        if (sp == null) return;
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String saved = sp.getString(KEY_TODAY_DATE, "");
        if (!today.equals(saved)) {
            sp.edit()
                    .putString(KEY_TODAY_DATE, today)
                    .putLong(KEY_TODAY_SEC, 0L)
                    .putInt(KEY_TODAY_SESSIONS, 0)
                    .apply();
        }
    }
}
