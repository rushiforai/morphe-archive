/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixScreenOffGuard.java
// Java / Android API 26+ / Clean-room Auto-Pause Playback Immediately When Screen Turns Off

package app.zaxor.extension.netflix;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;

/**
 * Addresses the 2026 Play Store complaint where Netflix continues playing audio after the user
 * locks the phone screen without providing a setting to stop it.
 *
 * <p>Registers a lightweight {@link Intent#ACTION_SCREEN_OFF} receiver only while
 * {@code PlayerActivity} is active and unregisters cleanly on destroy (zero leaks).</p>
 */
@SuppressWarnings("unused")
public final class NetflixScreenOffGuard {

    private static volatile BroadcastReceiver receiver;
    private static volatile Context registeredAppCtx;

    private static final class Api33 {
        static void registerNotExported(Context ctx, BroadcastReceiver r, IntentFilter filter) {
            ctx.registerReceiver(r, filter, Context.RECEIVER_NOT_EXPORTED);
        }
    }

    private NetflixScreenOffGuard() {
    }

    /** Pure-JVM decision rule: pause on screen-off only when requested and Background Playback is not active. */
    public static boolean shouldPauseOnScreenOff(
            boolean pauseOnScreenOffEnabled,
            boolean backgroundPlaybackActive,
            boolean blackoutActive
    ) {
        return pauseOnScreenOffEnabled && !backgroundPlaybackActive && !blackoutActive;
    }

    public static synchronized void onPlayerResumed(Context context) {
        if (context == null || receiver != null) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        BroadcastReceiver r = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                if (intent == null || !Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                    return;
                }
                boolean want = shouldPauseOnScreenOff(
                        NetflixSettings.isPauseOnScreenOff(),
                        NetflixSettings.isActive(NetflixPatchFeature.BACKGROUND_PLAYBACK),
                        NetflixPlayerToolbox.isBlackoutActive());
                if (want) {
                    NetflixLogger.info("Screen turned off — auto-pausing Netflix playback");
                    NetflixRuntime.pausePlaybackForNoisyOutput(ctx);
                }
            }
        };
        try {
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if (Build.VERSION.SDK_INT >= 33) {
                Api33.registerNotExported(app, r, filter);
            } else {
                app.registerReceiver(r, filter);
            }
            receiver = r;
            registeredAppCtx = app;
        } catch (Throwable t) {
            NetflixLogger.warn("NetflixScreenOffGuard register skipped: " + t.getMessage());
        }
    }

    public static synchronized void onPlayerDestroyed() {
        BroadcastReceiver r = receiver;
        Context app = registeredAppCtx;
        receiver = null;
        registeredAppCtx = null;
        if (r != null && app != null) {
            try {
                app.unregisterReceiver(r);
            } catch (Throwable ignored) {
            }
        }
    }
}
