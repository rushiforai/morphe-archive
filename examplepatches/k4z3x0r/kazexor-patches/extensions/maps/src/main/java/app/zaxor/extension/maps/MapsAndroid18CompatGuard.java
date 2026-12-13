/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;

/**
 * Android 15–18 Beta (API 35–38) runtime compatibility guard for Zaxor Maps.
 *
 * <p>Enforces edge-to-edge display cutout ALWAYS policy (API 30+), strict PendingIntent
 * mutability flags (API 31+), explicit broadcast receiver export flags (API 33+), and
 * safe diagnostic telemetry without using restricted hidden APIs.
 */
public final class MapsAndroid18CompatGuard {
    private MapsAndroid18CompatGuard() {}

    /** Returns true when running on Android 16+ (API 36+) or Android 18 Beta previews. */
    public static boolean isModernStrictAndroid() {
        return Build.VERSION.SDK_INT >= 36
                || (Build.VERSION.CODENAME != null && !"REL".equals(Build.VERSION.CODENAME));
    }

    /**
     * Applies Android 15–18 compliant cutout mode (ALWAYS on API 30+, avoiding deprecated
     * SHORT_EDGES warnings on edge-to-edge enforced Android 15–18 devices).
     */
    public static void applySafeEdgeToEdgeCutout(Window window) {
        if (window == null || Build.VERSION.SDK_INT < 30) return;
        try {
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null && lp.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS) {
                lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    /** Ensures PendingIntent flags always include IMMUTABLE or MUTABLE on API 31+. */
    public static int safePendingIntentFlags(int baseFlags, boolean mutable) {
        int cleaned = baseFlags & ~(PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_MUTABLE);
        if (Build.VERSION.SDK_INT >= 31) {
            return cleaned | (mutable ? PendingIntent.FLAG_MUTABLE : PendingIntent.FLAG_IMMUTABLE);
        }
        return cleaned;
    }

    /** Safely registers a BroadcastReceiver with explicit API 33–38 export flag compliance. */
    public static boolean safeRegisterReceiver(
            Context ctx,
            BroadcastReceiver receiver,
            IntentFilter filter,
            boolean exported) {
        if (ctx == null || receiver == null || filter == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                Api33Receiver.register(ctx, receiver, filter, exported);
            } else {
                ctx.registerReceiver(receiver, filter);
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @TargetApi(33)
    private static final class Api33Receiver {
        private Api33Receiver() {}

        static void register(Context ctx, BroadcastReceiver receiver, IntentFilter filter, boolean exported) {
            int flag = exported ? Context.RECEIVER_EXPORTED : Context.RECEIVER_NOT_EXPORTED;
            ctx.registerReceiver(receiver, filter, flag);
        }
    }

    /** Non-sensitive Android runtime summary for Diagnostics & Support Center. */
    public static String androidRuntimeSummary() {
        String codename = Build.VERSION.CODENAME != null ? Build.VERSION.CODENAME : "REL";
        String release = Build.VERSION.RELEASE != null ? Build.VERSION.RELEASE : "?";
        String strictTag = isModernStrictAndroid() ? "Strict-A16-A18-Guarded" : "Standard-API29+";
        return "Android " + release + " (API " + Build.VERSION.SDK_INT + "/" + codename + ") • " + strictTag;
    }
}
