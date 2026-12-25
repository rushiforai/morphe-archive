/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Process;
import android.os.SystemClock;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.lang.ref.WeakReference;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Single user-requested stop/resume sample. No wakeups, service or persistent history. */
final class BackgroundSample implements Application.ActivityLifecycleCallbacks {
    private static BackgroundSample pending;
    private static Point start, end;
    private final WeakReference<Activity> owner;
    private BackgroundSample(Activity a) { owner = new WeakReference<>(a); }

    static final class Point {
        final long elapsed, cpu;
        final int percent;
        Point(long elapsed, long cpu, int percent) {
            this.elapsed = elapsed;
            this.cpu = cpu;
            this.percent = percent >= 0 && percent <= 100 ? percent : -1;
        }
    }
    static boolean usable(Point from, Point to) {
        return from != null && to != null && from.elapsed >= 0 && from.cpu >= 0
            && to.elapsed - from.elapsed >= 30_000 && to.cpu >= from.cpu;
    }
    private static Point read(Context c) {
        int percent = -1;
        try {
            BatteryManager b = c.getSystemService(BatteryManager.class);
            if (b != null) percent = b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        } catch (RuntimeException ignored) { }
        return new Point(SystemClock.elapsedRealtime(), Process.getElapsedCpuTime(), percent);
    }
    private static boolean allowed(Activity a) {
        return SessionHealth.installed() && !ZaxorPrefs.isMasterPaused(a);
    }
    private void finish(Activity a, boolean discard) {
        if (pending != this) return;
        a.getApplication().unregisterActivityLifecycleCallbacks(this);
        pending = null;
        if (discard) start = end = null;
    }
    public void onActivityStopped(Activity a) {
        if (pending != this || a != owner.get() || start != null) return;
        if (!allowed(a) || a.isChangingConfigurations() || a.isFinishing()) { finish(a, true); return; }
        start = read(a);
    }
    public void onActivityResumed(Activity a) {
        if (pending != this) return;
        if (start == null || !allowed(a)) { finish(a, true); return; }
        end = read(a);
        finish(a, false);
    }
    public void onActivityDestroyed(Activity a) { if (a == owner.get() && start == null) finish(a, true); }
    public void onActivityCreated(Activity a, Bundle b) {}
    public void onActivityStarted(Activity a) {}
    public void onActivityPaused(Activity a) {}
    public void onActivitySaveInstanceState(Activity a, Bundle b) {}

    static void show(Activity a) {
        if (!allowed(a) || a != ZaloEnv.resumedActivity(a)) return;
        String title = label(a, "Background sample", "Đo hoạt động nền");
        AlertDialog.Builder dialog = new AlertDialog.Builder(a).setTitle(title);
        if (pending != null) {
            BackgroundSample request = pending;
            dialog.setMessage(label(a, "Waiting for this screen to stop. Press Home to begin.",
                "Đang chờ màn hình này dừng. Nhấn Home để bắt đầu."))
                .setPositiveButton(label(a, "Cancel sample", "Hủy đo"), (d, i) -> request.finish(a, true))
                .setNegativeButton(android.R.string.cancel, null).show();
            return;
        }
        String detail = "";
        if (usable(start, end)) {
            detail = label(a, "Time away", "Thời gian rời màn hình") + " · " + (end.elapsed - start.elapsed) / 1000 + " s\n"
                + label(a, "This process CPU time", "Thời gian CPU của tiến trình này") + " · " + (end.cpu - start.cpu) + " ms\n"
                + label(a, "Device battery", "Pin toàn máy") + " · " + (start.percent < 0 || end.percent < 0 ? "—"
                : start.percent + "% → " + end.percent + "%") + "\n\n";
        } else if (end != null) detail = label(a, "Sample too short or unavailable.\n\n", "Mẫu quá ngắn hoặc không hợp lệ.\n\n");
        dialog.setMessage(detail + label(a,
            "Start, press Home for at least 30 seconds, then return and reopen this panel. Battery includes all apps and charging. Only this process is measured for CPU. Results last until restart.",
            "Bấm Bắt đầu, nhấn Home ít nhất 30 giây rồi quay lại mở mục này. Mức pin gồm mọi ứng dụng và cả lúc sạc. CPU chỉ tính tiến trình này. Kết quả mất khi khởi động lại."))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(label(a, "Start", "Bắt đầu"), (d, i) -> {
                if (pending != null || !allowed(a) || a != ZaloEnv.resumedActivity(a)) return;
                start = end = null;
                pending = new BackgroundSample(a);
                a.getApplication().registerActivityLifecycleCallbacks(pending);
                Wave901.note(a, label(a, "Press Home to begin", "Nhấn Home để bắt đầu đo"));
            }).show();
    }
}
