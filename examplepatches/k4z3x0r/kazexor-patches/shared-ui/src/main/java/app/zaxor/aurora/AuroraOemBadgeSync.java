/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraOemBadgeSync.java
// Java / Android API 26–38 / Vivo OriginOS / FuntouchOS & OEM Launcher Stale Badge Dot Cleaner (Issues #246, #248)

package app.zaxor.aurora;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.SystemClock;

import java.util.Locale;

/**
 * Synchronizes Vivo / iQOO (OriginOS &amp; FuntouchOS) and OEM launcher icon badge counts without
 * cancelling active status-bar notifications (resolving GitHub Issues #246 and #248 where cached
 * launcher red-dot badges persisted after reading messages or enabling badge silencing).
 */
public final class AuroraOemBadgeSync {

    private static final long MIN_BROADCAST_INTERVAL_MS = 4000L;
    private static volatile long lastZeroBroadcastElapsedMs = 0L;

    private AuroraOemBadgeSync() {
    }

    public static boolean isVivoOrIqooDevice() {
        String mfg = Build.MANUFACTURER != null ? Build.MANUFACTURER.toLowerCase(Locale.ROOT) : "";
        String brand = Build.BRAND != null ? Build.BRAND.toLowerCase(Locale.ROOT) : "";
        return mfg.contains("vivo") || brand.contains("vivo") || brand.contains("iqoo");
    }

    /**
     * Dispatches a debounced zero-count Vivo/iQOO launcher badge update intent for the host package's
     * resolved main launcher component without touching status-bar notifications.
     */
    public static void clearStaleVivoLauncherBadge(Context context, String fallbackLauncherClass) {
        if (context == null || !isVivoOrIqooDevice()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastZeroBroadcastElapsedMs < MIN_BROADCAST_INTERVAL_MS) {
            return;
        }
        lastZeroBroadcastElapsedMs = now;
        try {
            String pkg = context.getPackageName();
            if (pkg == null || pkg.isEmpty()) {
                return;
            }
            String launcherCls = fallbackLauncherClass;
            try {
                Intent launchIntent = context.getPackageManager().getLaunchIntentForPackage(pkg);
                if (launchIntent != null) {
                    ComponentName comp = launchIntent.getComponent();
                    if (comp != null && comp.getClassName() != null && !comp.getClassName().isEmpty()) {
                        launcherCls = comp.getClassName();
                    }
                }
            } catch (Throwable ignored) {
            }
            if (launcherCls == null || launcherCls.isEmpty()) {
                return;
            }
            Intent intent = new Intent("launcher.action.CHANGE_APPLICATION_NOTIFICATION_NUM");
            intent.putExtra("packageName", pkg);
            intent.putExtra("className", launcherCls);
            intent.putExtra("notificationNum", 0);
            context.sendBroadcast(intent);
        } catch (Throwable ignored) {
        }
    }
}
