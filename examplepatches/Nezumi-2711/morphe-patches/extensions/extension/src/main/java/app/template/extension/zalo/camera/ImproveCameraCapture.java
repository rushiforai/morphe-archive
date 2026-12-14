package app.template.extension.zalo.camera;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Improve camera capture quality. Two independent Nezumi Settings toggles, both default on, read at
 * runtime by the two hooks the patch adds to Zalo's in-app camera:
 *
 * <ul>
 *   <li><b>Full-resolution photos</b>: Zalo's "use_legacy_approach" camera flag makes the quick camera
 *       snapshot the GL preview instead of calling takePicture(). {@link #useLegacyApproach} turns
 *       the flag off, so Zalo takes a real full-resolution photo.
 *   <li><b>Maximum quality capture</b>: the CameraX engine builds its ImageCapture with
 *       CAPTURE_MODE_MINIMIZE_LATENCY. {@link #captureMode} makes it CAPTURE_MODE_MAXIMIZE_QUALITY.
 * </ul>
 *
 * <p>Both are read when the camera is set up (the legacy flag once per camera session start, the
 * capture mode when the CameraX use cases are built), so a toggle applies from the next camera open.
 */
public final class ImproveCameraCapture {
    private ImproveCameraCapture() { }

    private static final String TAG = "ImproveCameraCapture";
    private static final int CAPTURE_MODE_MAXIMIZE_QUALITY = 0;

    /** Zalo's use_legacy_approach value: false (real photo capture) when the toggle is on, else unchanged. */
    public static boolean useLegacyApproach(boolean original) {
        try {
            if (realPhotoCapture()) return false;
        } catch (Throwable failure) {
            NezumiLog.e(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY, TAG, "legacy flag hook failed", failure);
        }
        return original;
    }

    /** ImageCapture capture mode: CAPTURE_MODE_MAXIMIZE_QUALITY (0) when the toggle is on, else unchanged. */
    public static int captureMode(int original) {
        try {
            if (maximumQuality()) return CAPTURE_MODE_MAXIMIZE_QUALITY;
        } catch (Throwable failure) {
            NezumiLog.e(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY, TAG, "capture mode hook failed", failure);
        }
        return original;
    }

    private static boolean realPhotoCapture() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY),
            NezumiPrefs.CAMERA_REAL_PHOTO, true);
    }

    private static boolean maximumQuality() {
        return NezumiPrefs.bool(ZaloEnv.appContext(Patch.IMPROVE_CAMERA_CAPTURE_QUALITY),
            NezumiPrefs.CAMERA_MAX_QUALITY, true);
    }
}
