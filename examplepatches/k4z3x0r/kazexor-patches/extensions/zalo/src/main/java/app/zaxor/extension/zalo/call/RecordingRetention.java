/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Opt-in background retention sweeper for {@code Music/ZaloRecordings} and {@code Movies/ZaloRecordings}.
 * Deletes app-owned recordings older than the user's chosen retention window (30 / 60 / 90 days)
 * at most once per 24 hours, with single-flight execution and a plausible-epoch safety floor.
 */
public final class RecordingRetention {
    private static final String TAG = "RecordingRetention";
    private static final long SWEEP_INTERVAL_MS = 24L * 60L * 60L * 1000L;
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    /** 2020-01-01T00:00:00Z — protects recordings with bogus/0/1970 filesystem timestamps. */
    public static final long MIN_PLAUSIBLE_EPOCH_MS = 1_577_836_800_000L;

    private static final AtomicBoolean SWEEPING = new AtomicBoolean(false);
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-recording-retention");
        t.setDaemon(true);
        return t;
    });

    private RecordingRetention() { }

    public static int normalizeDays(int days) {
        return (days == 30 || days == 60 || days == 90) ? days : 0;
    }

    public static int retentionDays(Context context) {
        if (context == null) return 0;
        return normalizeDays(ZaxorPrefs.integer(context, ZaxorPrefs.CALL_RECORDING_RETENTION_DAYS, 0));
    }

    /** Pure cutoff helper for unit tests; refuses implausible pre-2020 timestamps. */
    public static boolean isExpired(long itemTimestampMs, long nowMs, int retentionDays) {
        int days = normalizeDays(retentionDays);
        if (days <= 0) return false;
        if (itemTimestampMs < MIN_PLAUSIBLE_EPOCH_MS || nowMs < MIN_PLAUSIBLE_EPOCH_MS) return false;
        if (nowMs <= itemTimestampMs) return false;
        return (nowMs - itemTimestampMs) > (days * DAY_MS);
    }

    /** Pure rate-limit helper for unit tests. */
    public static boolean shouldSweepNow(long lastSweepMs, long nowMs) {
        return lastSweepMs <= 0L || nowMs - lastSweepMs >= SWEEP_INTERVAL_MS;
    }

    /** Schedules an asynchronous cleanup pass if retention is enabled and due. */
    public static void maybeSweepAsync(Context context) {
        if (context == null) return;
        int days = retentionDays(context);
        if (days <= 0) return;
        SharedPreferences prefs = ZaxorPrefs.of(context);
        long now = System.currentTimeMillis();
        long last = prefs.getLong(ZaxorPrefs.CALL_RECORDING_RETENTION_LAST_SWEEP, 0L);
        if (!shouldSweepNow(last, now)) return;
        if (!SWEEPING.compareAndSet(false, true)) return;
        Context app = context.getApplicationContext();
        WORKER.execute(() -> runSweep(app, days, now));
    }

    private static void runSweep(Context context, int days, long nowMs) {
        try {
            List<RecordingLibrary.Item> items = RecordingLibrary.scanRecordings(context, true);
            int deleted = 0;
            for (RecordingLibrary.Item item : items) {
                if (isExpired(item.dateAddedMs, nowMs, days)) {
                    if (RecordingLibrary.deleteItem(context, item)) deleted++;
                }
            }
            ZaxorPrefs.of(context).edit()
                .putLong(ZaxorPrefs.CALL_RECORDING_RETENTION_LAST_SWEEP, nowMs)
                .apply();
            if (deleted > 0) {
                ZaxorLog.i(Patch.CALL_RECORDING, TAG, "pruned " + deleted + " recordings older than " + days + "d");
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "retention sweep failed", failure);
        } finally {
            SWEEPING.set(false);
        }
    }
}
