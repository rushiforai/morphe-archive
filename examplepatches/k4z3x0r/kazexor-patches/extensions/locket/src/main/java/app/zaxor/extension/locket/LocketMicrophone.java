// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMicrophone.java
// Java / Android API 26+ / Video recording microphone permission & live mute/unmute bridge

package app.zaxor.extension.locket;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;

/**
 * Manages microphone audio enablement and {@code RECORD_AUDIO} permission for Locket's
 * VisionCamera video recorder, controlled live via Settings or the viewfinder drawer.
 */
@SuppressWarnings("unused")
public final class LocketMicrophone {

    private static final int REQUEST_CODE = 0x5245;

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
            if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                return;
            }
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
     * Returns stock {@code true} when master Pause is on or the patch is inactive/not applied;
     * otherwise mirrors the live Microphone Audio toggle.
     */
    public static Boolean audioEnabled() {
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                || LocketPatchesSettings.isPaused()) {
            return Boolean.TRUE;
        }
        return Boolean.valueOf(LocketPatchesSettings.isActive(LocketPatchFeature.MICROPHONE_AUDIO));
    }
}
