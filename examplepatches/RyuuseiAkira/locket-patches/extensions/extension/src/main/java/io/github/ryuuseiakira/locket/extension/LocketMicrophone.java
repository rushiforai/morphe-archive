// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketMicrophone.java
// Java / Android API 26+ / VisionCamera microphone audio permission & live toggle bridge

package io.github.ryuuseiakira.locket.extension;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages microphone audio enablement and {@code RECORD_AUDIO} runtime permission for Locket's
 * VisionCamera video recorder ({@code VideoOutputOptions.getEnableAudio()}), controlled live via
 * Locket Patches Settings or the viewfinder drawer.
 *
 * <p>Adapted from upstream {@code toidicakhia/morphe-app-patches} and
 * {@code k4z3x0r/kazexor-patches} (GPL-3.0), hardened for permission safety:
 * <ul>
 *   <li>Stock Locket passes {@code enableAudio: false}, so {@link #audioEnabled()} always returns
 *       {@link Boolean#FALSE} when the patch is not applied, paused, or disabled.</li>
 *   <li>Checks {@link Manifest.permission#RECORD_AUDIO} before returning {@link Boolean#TRUE} so
 *       CameraX {@code PendingRecording.withAudioEnabled()} never throws a
 *       {@link SecurityException} when permission has not been granted.</li>
 *   <li>Prompts for {@code RECORD_AUDIO} at most once automatically on a first recording attempt
 *       with default-ON mic, and never nags after denial unless explicitly tapped by the user.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketMicrophone {

    private static final int REQUEST_CODE = 0x5245;
    private static final String PREFS_NAME = "locket_patches_prefs";
    private static final String KEY_MIC_PROMPTED = "lp_mic_prompted";

    private static final AtomicBoolean DENIED_LOGGED = new AtomicBoolean(false);
    private static final AtomicBoolean PROMPTED_THIS_SESSION = new AtomicBoolean(false);

    private LocketMicrophone() {
    }

    /**
     * Returns {@code true} iff {@code context} is non-null and holds
     * {@link Manifest.permission#RECORD_AUDIO}.
     */
    public static boolean hasPermission(Context context) {
        if (context == null) {
            return false;
        }
        try {
            return context.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    /**
     * Safely requests {@link Manifest.permission#RECORD_AUDIO} on the UI thread when
     * {@link LocketPatchFeature#MICROPHONE_AUDIO} is applied and active and permission is not yet
     * granted.
     */
    public static void requestIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                PROMPTED_THIS_SESSION.set(false);
                return;
            }
            if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                    || !LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO)) {
                return;
            }
            if (hasPermission(activity)) {
                return;
            }
            try {
                LocketAppLock.onSystemPermissionPromptStarted();
                activity.requestPermissions(
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        REQUEST_CODE
                );
                markPrompted(activity);
            } catch (RuntimeException ex) {
                PROMPTED_THIS_SESSION.set(false);
                LocketPatchesLogger.warn("Mic", "Failed to request RECORD_AUDIO: " + ex.getMessage());
            }
        });
    }

    /**
     * Requests {@link Manifest.permission#RECORD_AUDIO} once on the first recording attempt with
     * default-ON microphone audio, recording {@code lp_mic_prompted} in app-private
     * {@link SharedPreferences} so a user denial is never nagged on subsequent recordings.
     */
    public static void requestOnceIfNeverPrompted(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                || !LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO)) {
            return;
        }
        if (hasPermission(activity)) {
            return;
        }
        if (hasPromptedBefore(activity)) {
            return;
        }
        if (!PROMPTED_THIS_SESSION.compareAndSet(false, true)) {
            return;
        }
        requestIfNeeded(activity);
    }

    /**
     * Called by patched {@code VideoOutputOptions.getEnableAudio()}.
     *
     * <p>Returns {@link Boolean#FALSE} whenever the patch is not applied, master Pause is ON, the
     * toggle is OFF, or {@link Manifest.permission#RECORD_AUDIO} is not granted (matching stock
     * Locket's {@code enableAudio: false} and preventing CameraX {@link SecurityException}).
     * Returns {@link Boolean#TRUE} only when active and {@code RECORD_AUDIO} is granted.
     */
    public static Boolean audioEnabled() {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                || LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO)) {
            return Boolean.FALSE;
        }
        Activity resumed = LocketLifecycle.getResumedActivity();
        Context ctx = LocketJsChannel.resolveAppContext();
        if (ctx == null) {
            ctx = resumed;
        }
        if (hasPermission(ctx)) {
            DENIED_LOGGED.set(false);
            return Boolean.TRUE;
        }
        if (DENIED_LOGGED.compareAndSet(false, true)) {
            LocketPatchesLogger.warn(
                    "Mic",
                    "RECORD_AUDIO permission not granted; recording silent video to prevent SecurityException"
            );
        }
        requestOnceIfNeverPrompted(resumed);
        return Boolean.FALSE;
    }

    /**
     * Returns {@code true} iff microphone recording is applied, active, and holds
     * {@link Manifest.permission#RECORD_AUDIO} (drives viewfinder drawer mic icon visuals).
     */
    public static boolean isEffectivelyEnabled(Context context) {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO)
                && hasPermission(context);
    }

    private static boolean hasPromptedBefore(Context context) {
        SharedPreferences prefs = resolvePrefs(context);
        return prefs != null && prefs.getBoolean(KEY_MIC_PROMPTED, false);
    }

    private static void markPrompted(Context context) {
        PROMPTED_THIS_SESSION.set(true);
        SharedPreferences prefs = resolvePrefs(context);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_MIC_PROMPTED, true).apply();
        }
    }

    private static SharedPreferences resolvePrefs(Context context) {
        if (context == null) {
            return null;
        }
        try {
            Context app = context.getApplicationContext();
            Context target = app != null ? app : context;
            return target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (RuntimeException ex) {
            return null;
        }
    }
}
