/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMicrophone.java
// Java / Android API 26+ / Video recording microphone permission & live mute/unmute bridge

package app.zaxor.extension.locket;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.SystemClock;

/**
 * Manages microphone audio enablement and {@code RECORD_AUDIO} permission for Locket's
 * VisionCamera video recorder, controlled live via Settings or the viewfinder drawer.
 */
@SuppressWarnings("unused")
public final class LocketMicrophone {

    private static final int REQUEST_CODE = 0x5245;
    private static final long PERMISSION_PROMPT_COOLDOWN_MS = 5_000L;
    private static volatile long lastPromptUptimeMs;

    private LocketMicrophone() {
    }

    /** Requests {@code RECORD_AUDIO} permission when microphone audio is enabled for recording. */
    public static void requestIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO)) {
                return;
            }
            if (hasRecordAudioPermission(activity)) {
                return;
            }
            long now = safeUptimeMillis();
            if (now > 0L && (now - lastPromptUptimeMs) < PERMISSION_PROMPT_COOLDOWN_MS) {
                return;
            }
            lastPromptUptimeMs = now;
            try {
                activity.requestPermissions(
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        REQUEST_CODE
                );
            } catch (RuntimeException ex) {
                LocketPatchesLogger.warn("Mic", "Failed to request RECORD_AUDIO: " + ex.getMessage());
            }
        });
    }

    /**
     * Called by patched {@code VideoOutputOptions.getEnableAudio()}.
     *
     * <p>Stock Locket {@code Home} passes {@code enableAudio = false}. When master Pause is active
     * or the patch is not applied/disabled, returns stock {@code false}. When enabled, verifies
     * {@code RECORD_AUDIO} permission before returning {@code true} so CameraX
     * {@code PendingRecording.withAudioEnabled()} never aborts video recording with a
     * {@link SecurityException}; if missing, automatically requests permission and falls back to
     * silent capture for the current recording attempt.
     */
    public static Boolean audioEnabled() {
        boolean applied = LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO);
        boolean paused = LocketPatchesSettings.isPaused();
        boolean active = LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO);
        if (!applied || paused || !active) {
            return Boolean.FALSE;
        }
        Activity currentActivity = LocketPatchesEntry.getCurrentActivity();
        Context ctx = currentActivity != null ? currentActivity : LocketPatchesSettings.getAppContext();
        boolean granted = hasRecordAudioPermission(ctx);
        if (!granted) {
            LocketPatchesLogger.warn(
                    "Mic",
                    "RECORD_AUDIO permission not granted; requesting permission and falling back to silent recording"
            );
            requestIfNeeded(currentActivity);
        }
        return Boolean.valueOf(resolveAudioEnabled(applied, paused, active, granted));
    }

    /** Pure-JVM testable decision rule for VisionCamera {@code VideoOutputOptions.getEnableAudio()}. */
    static boolean resolveAudioEnabled(
            boolean applied,
            boolean paused,
            boolean featureActive,
            boolean hasRecordAudioPermission
    ) {
        return applied && !paused && featureActive && hasRecordAudioPermission;
    }

    /** Returns {@code true} when {@code RECORD_AUDIO} is granted on {@code context}. */
    static boolean hasRecordAudioPermission(Context context) {
        if (context == null) {
            return false;
        }
        try {
            return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }
}
