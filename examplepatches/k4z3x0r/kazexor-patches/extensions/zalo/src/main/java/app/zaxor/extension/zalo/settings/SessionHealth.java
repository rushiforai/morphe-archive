/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.os.Build;
import android.os.Debug;
import android.os.Process;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;
import app.zaxor.extension.zalo.extras.ZaloRemoteConfig;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.util.List;
import java.util.Locale;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;

/** Process-local timings. Historical exit counts are read only on an explicit request. */
public final class SessionHealth {
    private SessionHealth() {}
    private static volatile long firstDraw = -1, firstResume = -1;
    private static boolean reading;
    static boolean installed() {
        return (ZaloRemoteConfig.bakedCapabilities() & ZaloRemoteConfig.CAP_HIDDEN_LAB) != 0;
    }
    static long interval(long start, long end) { return start < 0 || end < start ? -1 : end - start; }

    public static void resumed(Activity activity) {
        if (firstDraw >= 0) return;
        try {
            if (!installed() || ZaxorPrefs.isMasterPaused(activity)) return;
            View root = activity.getWindow().getDecorView();
            long resume = SystemClock.uptimeMillis();
            ViewTreeObserver observer = root.getViewTreeObserver();
            if (!observer.isAlive()) return;
            ViewTreeObserver.OnPreDrawListener listener = new ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    ViewTreeObserver tree = root.getViewTreeObserver();
                    if (tree.isAlive()) tree.removeOnPreDrawListener(this);
                    if (firstDraw < 0 && activity == ZaloEnv.resumedActivity(activity) && !ZaxorPrefs.isMasterPaused(activity)) {
                        firstResume = resume;
                        firstDraw = SystemClock.uptimeMillis();
                    }
                    return true;
                }
            };
            observer.addOnPreDrawListener(listener);
        } catch (RuntimeException | LinkageError ignored) { }
    }

    static final class Counts {
        int total, anr, crash, lowMemory;
        void add(int reason) {
            total++;
            switch (reason) {
                case ApplicationExitInfo.REASON_ANR -> anr++;
                case ApplicationExitInfo.REASON_CRASH, ApplicationExitInfo.REASON_CRASH_NATIVE -> crash++;
                case ApplicationExitInfo.REASON_LOW_MEMORY -> lowMemory++;
                default -> { }
            }
        }
    }
    @android.annotation.TargetApi(30)
    private static final class Api30 {
        static Counts read(Context context) {
            ActivityManager manager = context.getSystemService(ActivityManager.class);
            if (manager == null) return null;
            List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(context.getPackageName(), 0, 32);
            if (exits == null || exits.isEmpty()) return null;
            Counts counts = new Counts();
            for (ApplicationExitInfo exit : exits) if (exit != null) counts.add(exit.getReason());
            return counts.total == 0 ? null : counts;
        }
    }
    private static boolean active(Activity a) {
        return installed() && a == ZaloEnv.resumedActivity(a) && !ZaxorPrefs.isMasterPaused(a);
    }
    static void show(Activity a) {
        if (reading || !active(a)) return;
        reading = true;
        Context context = a.getApplicationContext();
        Wave901.io.execute(() -> {
            Counts counts = null;
            long pss = 0;
            try {
                pss = Debug.getPss();
                if (Build.VERSION.SDK_INT >= 30) counts = Api30.read(context);
            } catch (RuntimeException | LinkageError ignored) { }
            long memory = pss;
            Counts summary = counts;
            Wave901.main.post(() -> {
                reading = false;
                if (!active(a)) return;
                StringBuilder text = new StringBuilder();
                long draw = firstDraw;
                long process = interval(Process.getStartUptimeMillis(), draw);
                long resume = interval(firstResume, draw);
                if (process >= 0 && resume >= 0) {
                    text.append(label(a, "Process start to first observed pre-draw", "Từ lúc tạo tiến trình đến trước lần vẽ đầu ghi nhận"))
                        .append(" · ").append(process).append(" ms\n")
                        .append(label(a, "Resume to pre-draw", "Từ lúc màn hình hoạt động đến trước khi vẽ"))
                        .append(" · ").append(resume).append(" ms\n")
                        .append(label(a, "Includes any time already running in the background. This is not time to interaction.",
                            "Có thể gồm thời gian chạy nền. Chưa đo thời gian đến khi tương tác được."));
                } else text.append(label(a, "Startup sample unavailable", "Chưa có mẫu khởi động"));
                if (memory > 0) text.append(String.format(Locale.getDefault(), "\nPSS · %.1f MiB", memory / 1024.0));
                text.append("\n\n");
                if (summary == null) text.append(label(a, "No exit history available", "Chưa có lịch sử dừng ứng dụng"));
                else text.append(label(a, "Recent app process exits across versions", "Lần dừng tiến trình gần đây trên các phiên bản"))
                    .append(" · ").append(summary.total).append("\nANR · ").append(summary.anr)
                    .append(label(a, "\nCrashes · ", "\nLỗi làm ứng dụng dừng · ")).append(summary.crash)
                    .append(label(a, "\nLow memory · ", "\nThiếu bộ nhớ · ")).append(summary.lowMemory);
                Transparency.info(a, label(a, "Startup and app exits", "Khởi động và lịch sử dừng ứng dụng"), text.toString());
            });
        });
    }
}
