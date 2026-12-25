/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.os.Debug;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraPerformanceGovernor;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.util.Locale;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.Wave901.*;

/** User-triggered session samples. No persistence, account information or network traffic. */
final class RuntimeSample {
    private static String previous;
    private static boolean running;
    private static int generation;

    static void measure(Activity a) {
        if (running || a.isFinishing() || a.isDestroyed()) return;
        running = true;
        int request = ++generation;
        note(a, label(a, "Sampling the next 30 frames…", "Đang đo 30 khung hình tiếp theo…"));
        Runnable cancel = AuroraMotion.measureFrameTiming(a, 30, sample -> {
            if (generation != request) return;
            running = false;
            if (sample == null || sample.sampleCount < 6 || !visible(a)) return;
            AuroraPerformanceGovernor.adapt(a, null);
            String thermal = AuroraPerformanceGovernor.thermalLabel(AuroraPerformanceGovernor.getLastThermalStatus());
            boolean saver = AuroraPerformanceGovernor.isLastPowerSaveMode();
            io.execute(() -> {
                long pss = Debug.getPss();
                main.post(() -> {
                    if (request != generation || !visible(a)) return;
                    String result = String.format(Locale.getDefault(), "%.1f FPS · p95 %.1f ms\n%s %d/%d · PSS %.1f MiB\n%s · %s",
                        sample.avgFps, sample.p95FrameMs, label(a, "Slow frames", "Khung hình chậm"), sample.jankFrames,
                        sample.sampleCount, pss / 1024.0, thermal, saver ? label(a, "Battery saver on", "Đang tiết kiệm pin") : label(a, "Battery saver off", "Không tiết kiệm pin"));
                    String display = previous == null ? result : result + "\n\n" + label(a, "Previous sample", "Lần đo trước") + "\n" + previous;
                    previous = result;
                    Transparency.info(a, label(a, "Current screen", "Màn hình hiện tại"), display);
                });
            });
        });
        main.postDelayed(() -> {
            if (generation != request || !running) return;
            cancel.run();
            running = false;
            if (visible(a)) note(a, label(a, "Frame sample unavailable", "Không lấy được mẫu khung hình"));
        }, 5000);
    }

    private static boolean visible(Activity a) {
        return !a.isFinishing() && !a.isDestroyed() && a == ZaloEnv.resumedActivity(a);
    }
}
