/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixNoisyGuard.java
package app.zaxor.extension.netflix;

import android.annotation.TargetApi;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.Toast;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 100% Non-Root Auto-Pause on Headphone/Bluetooth Disconnect ({@link AudioManager#ACTION_AUDIO_BECOMING_NOISY}).
 * Uses {@code RECEIVER_NOT_EXPORTED} on API 33+, ignores isolated processes, and dispatches explicit
 * {@link KeyEvent#KEYCODE_MEDIA_PAUSE} (never toggle) only when playback is active.
 */
@SuppressWarnings("unused")
public final class NetflixNoisyGuard {

    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
    private static volatile Handler mainHandler;
    private static volatile boolean playerForeground;
    private static volatile long lastNoisyDispatchMs;

    private NetflixNoisyGuard() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            h = new Handler(Looper.getMainLooper());
            mainHandler = h;
        }
        return h;
    }

    public static void setPlayerForeground(boolean foreground) {
        playerForeground = foreground;
    }

    public static boolean isPlayerForeground() {
        return playerForeground;
    }

    public static void register(Context context) {
        if (context == null) {
            return;
        }
        try {
            if (Process.isIsolated()) {
                return;
            }
        } catch (Throwable ignored) {
        }
        if (!REGISTERED.compareAndSet(false, true)) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            IntentFilter filter = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    if (intent == null || !AudioManager.ACTION_AUDIO_BECOMING_NOISY.equals(intent.getAction())) {
                        return;
                    }
                    handleBecomingNoisy(appCtx);
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                registerNotExportedApi33(appCtx, receiver, filter);
            } else {
                appCtx.registerReceiver(receiver, filter);
            }
        } catch (Throwable t) {
            REGISTERED.set(false);
            NetflixLogger.warn("NetflixNoisyGuard register skipped: " + t.getMessage());
        }
    }

    @TargetApi(33)
    private static void registerNotExportedApi33(Context appCtx, BroadcastReceiver receiver, IntentFilter filter) {
        appCtx.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
    }

    static synchronized boolean shouldPauseOnNoisy(boolean featureActive, boolean fgPlayer, boolean recentPlayback, boolean musicActive, long nowMs) {
        if (!featureActive) {
            return false;
        }
        if (!fgPlayer && !recentPlayback) {
            return false;
        }
        if (!musicActive && !recentPlayback) {
            return false;
        }
        if (lastNoisyDispatchMs > 0L && nowMs >= lastNoisyDispatchMs && (nowMs - lastNoisyDispatchMs) < 1_000L) {
            return false;
        }
        lastNoisyDispatchMs = nowMs;
        return true;
    }

    private static void handleBecomingNoisy(final Context appCtx) {
        try {
            AudioManager am = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) {
                return;
            }
            boolean active = NetflixSettings.isActive(NetflixPatchFeature.AUTO_PAUSE_NOISY);
            boolean recent = NetflixPlayerToolbox.hasRecentPlaybackHeartbeat();
            long now = SystemClock.elapsedRealtime();
            if (!shouldPauseOnNoisy(active, playerForeground, recent, am.isMusicActive(), now)) {
                return;
            }
            long evTime = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(evTime, evTime, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(evTime, evTime, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            NetflixLogger.info("Auto-paused playback on headphone/Bluetooth disconnect");
            if (playerForeground && !NetflixAppLock.isLocked()) {
                getMainHandler().post(new Runnable() {
                    @Override
                    public void run() {
                        if (NetflixAppLock.isLocked()) {
                            return;
                        }
                        try {
                            Toast.makeText(
                                    appCtx,
                                    NetflixI18n.t("Đã tự tạm dừng khi ngắt tai nghe", "Auto-paused on headphone disconnect"),
                                    Toast.LENGTH_SHORT
                            ).show();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable t) {
            NetflixLogger.warn("NetflixNoisyGuard dispatch skipped: " + t.getMessage());
        }
    }

    static void resetForTest() {
        REGISTERED.set(false);
        playerForeground = false;
        lastNoisyDispatchMs = 0L;
    }
}
