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
        if (activity == null || !LocketSettings.isRecordVideoActive()) {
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
    }
}
