package dev.androidtv.patches.whatsapp.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import dev.androidtv.patches.whatsapp.shared.Constants

/**
 * Enable USB camera in WhatsApp video calls.
 *
 * WhatsApp gates video calling on the `android.hardware.camera.any` system feature. Android TV
 * devices with only an external UVC camera do not declare that feature, so WhatsApp's
 * `HardwareCapabilities` check is false and `VoipCameraManager.getTargetApiVersion()` returns `0`.
 * That makes video calls use a dummy camera implementation; the USB camera is never opened.
 *
 * The patch makes `HardwareCapabilities` report camera support, forces the camera API selection to
 * Camera2 (`2`), and treats the external camera as front-facing so WhatsApp's default front-camera
 * lookup finds it. The app still requires the normal CAMERA permission before it can open the camera.
 *
 * The patch is intentionally limited to WhatsApp 2.27.1.71 (version code 270107149). See
 * `docs/patches/whatsapp/usb-camera.md` for details.
 */
@Suppress("unused")
val enableUsbCameraPatch = patch(
    name = "Enable USB camera in video calls",
    description = "Forces WhatsApp video calls to use Camera2 and report camera hardware support so an external USB camera works on Android TV. Requires the CAMERA permission; pinned to WhatsApp 2.27.1.71.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        VoipCameraManagerGetTargetApiVersionFingerprint.method.returnEarly(2)
        HardwareCapabilitiesHasCameraFingerprint.method.returnEarly(true)
        PjCameraInfoIsFrontFacingFingerprint.method.returnEarly(true)
    }
}
