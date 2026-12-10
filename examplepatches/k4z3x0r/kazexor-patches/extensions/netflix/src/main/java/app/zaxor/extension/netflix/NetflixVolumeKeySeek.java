/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixVolumeKeySeek.java
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;

import java.lang.ref.WeakReference;

/**
 * 100% Non-Root Volume-Key Long-Press Seek for Netflix {@code PlayerActivity}.
 * - Long-press Volume Up (>= holdMs): seek forward by configured seek step (default +15s).
 * - Long-press Volume Down (>= holdMs): seek backward by configured seek step (default -15s).
 * - Short tap Volume Up / Down: normal STREAM_MUSIC / suggested stream volume adjustment with system UI.
 * Works hands-free even while Player Touch Lock or OLED Blackout is active, while strictly yielding
 * to App Lock, active phone/VoIP calls ({@link AudioManager#MODE_NORMAL}), and screenshot chords.
 */
@SuppressWarnings("unused")
public final class NetflixVolumeKeySeek {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static volatile Runnable pendingLongPress;
    private static volatile int activeKeyCode;
    private static volatile boolean longPressTriggered;

    private NetflixVolumeKeySeek() {
    }

    public static boolean onDispatchKeyEvent(final Activity activity, KeyEvent event) {
        if (activity == null || event == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        if (NetflixAppLock.isLocked()) {
            cancelPending();
            return false;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.VOLUME_KEY_SEEK)) {
            cancelPending();
            return false;
        }
        int keyCode = event.getKeyCode();
        if (keyCode != KeyEvent.KEYCODE_VOLUME_UP && keyCode != KeyEvent.KEYCODE_VOLUME_DOWN) {
            // Cancel any pending volume hold immediately if another key (e.g., Power chord) is pressed.
            cancelPending();
            return false;
        }
        if (!isAudioModeNormal(activity)) {
            cancelPending();
            return false;
        }

        int action = event.getAction();
        if (action == KeyEvent.ACTION_DOWN) {
            if (event.getRepeatCount() == 0) {
                cancelPending();
                activeKeyCode = keyCode;
                longPressTriggered = false;
                final int code = keyCode;
                final WeakReference<Activity> actRef = new WeakReference<>(activity);
                final Runnable[] selfRef = new Runnable[1];
                final Runnable r = new Runnable() {
                    @Override
                    public void run() {
                        if (pendingLongPress != selfRef[0] || activeKeyCode != code) {
                            return;
                        }
                        if (!NetflixSettings.isActive(NetflixPatchFeature.VOLUME_KEY_SEEK) || NetflixAppLock.isLocked()) {
                            return;
                        }
                        Activity a = actRef.get();
                        if (a == null || a.isFinishing() || a.isDestroyed() || !isAudioModeNormal(a)) {
                            return;
                        }
                        longPressTriggered = true;
                        int step = NetflixSettings.getSeekStepSeconds();
                        int delta = (code == KeyEvent.KEYCODE_VOLUME_UP) ? step : -step;
                        NetflixPlayerToolbox.seekRelativeSeconds(a, delta);
                    }
                };
                selfRef[0] = r;
                pendingLongPress = r;
                MAIN.postDelayed(r, NetflixSettings.getVolumeKeyHoldMs());
            }
            return true;
        }
        if (action == KeyEvent.ACTION_UP) {
            boolean wasActive = (activeKeyCode == keyCode);
            boolean didLong = longPressTriggered;
            cancelPending();
            if (wasActive && !didLong && !event.isCanceled()) {
                adjustMusicVolume(activity, keyCode == KeyEvent.KEYCODE_VOLUME_UP
                        ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER);
            }
            return wasActive;
        }
        cancelPending();
        return false;
    }

    private static boolean isAudioModeNormal(Context ctx) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            return am == null || am.getMode() == AudioManager.MODE_NORMAL;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void cancelPending() {
        Runnable r = pendingLongPress;
        pendingLongPress = null;
        if (r != null) {
            MAIN.removeCallbacks(r);
        }
        activeKeyCode = 0;
        longPressTriggered = false;
    }

    private static void adjustMusicVolume(Context ctx, int direction) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && !am.isVolumeFixed()) {
                am.adjustSuggestedStreamVolume(direction, AudioManager.STREAM_MUSIC, AudioManager.FLAG_SHOW_UI);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Pure clamping helper for relative seeks (unit-testable on JVM).
     * Returns {@code -1L} when {@code currentPosMs < 0L} so unknown playback positions never jump to 00:00/00:15.
     */
    static long computeRelativeSeekTargetMs(long currentPosMs, int deltaSeconds) {
        if (currentPosMs < 0L) {
            return -1L;
        }
        long target = currentPosMs + (deltaSeconds * 1000L);
        return Math.max(0L, target);
    }

    static void resetForTest() {
        cancelPending();
    }
}
