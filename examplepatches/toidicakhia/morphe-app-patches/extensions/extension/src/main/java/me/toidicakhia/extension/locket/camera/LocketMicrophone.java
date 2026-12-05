package me.toidicakhia.extension.locket.camera;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;

import me.toidicakhia.extension.locket.LocketSettings;

/**
 * Requests microphone access for Locket's video recorder.
 *
 * <p>Stock Locket records silent videos, so it never asks for the
 * {@code RECORD_AUDIO} permission even though it is declared in the manifest.
 * Enabling audio without this request makes the camera fail with a security
 * exception, so ask once the activity is ready.
 */
@SuppressWarnings("unused")
public final class LocketMicrophone {

    private static final int REQUEST_CODE = 0x5245;

    private LocketMicrophone() {
    }

    /** Asks for microphone access when the Record video switch is active. */
    public static void requestIfNeeded(Activity activity) {
        if (activity == null) {
            return;
        }
        // React Native module methods run on its native-modules thread, but
        // Activity.requestPermissions must be called from the UI thread.
        activity.runOnUiThread(() -> {
            if (!LocketSettings.isRecordVideoActive()) {
                return;
            }
            if (activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                    == PackageManager.PERMISSION_GRANTED) {
                return;
            }

            activity.requestPermissions(
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    REQUEST_CODE
            );
        });
    }

    /**
     * Read by the patched VisionCamera video-output getter while a recording is
     * prepared. Locket's JS always asks for audio, so the mic toggle decides
     * whether the recorder actually opens an audio track.
     */
    public static Boolean audioEnabled() {
        if (!LocketSettings.isRecordVideoActive()) {
            return Boolean.TRUE;
        }
        return LocketSettings.isMicrophoneEnabled();
    }
}
