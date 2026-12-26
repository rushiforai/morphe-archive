package dev.androidtv.patches.whatsapp.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Finds the method in [VoipCameraManager] that selects the camera API for video calls.
 *
 * It returns `0` when WhatsApp's camera hardware capability check is false, `1` for Camera1, and
 * `2` for Camera2. On devices without the `android.hardware.camera.any` system feature (like many
 * Android TV boxes), it returns `0` and WhatsApp falls back to a dummy camera.
 */
object VoipCameraManagerGetTargetApiVersionFingerprint : Fingerprint(
    definingClass = "Lcom/whatsapp/calling/camera/VoipCameraManager;",
    name = "getTargetApiVersion",
    isStatic = false,
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(
        methodCall(smali = "LX/F96;->A00(LX/F96;)Z"),
        string("camera2_required_hardware_support_level"),
    ),
)

/**
 * Finds `HardwareCapabilities.A00()`, the camera hardware capability check behind
 * `android.hardware.camera.any`.
 *
 * Android TV devices with only an external USB camera do not declare that system feature, so the
 * check is false even though Android's camera service exposes the USB camera.
 */
object HardwareCapabilitiesHasCameraFingerprint : Fingerprint(
    definingClass = "LX/F96;",
    name = "A00",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("LX/F96;"),
    filters = listOf(
        methodCall(smali = "LX/000;->A0E(LX/00J;)Z"),
    ),
)

/**
 * Finds `PjCameraInfo.isFrontFacing()`, used when WhatsApp selects a camera for a requested type
 * (front, back, or screen share).
 *
 * Android reports an external UVC camera with `LENS_FACING_EXTERNAL`, which WhatsApp maps to a
 * non-front-facing camera. Its default video-call lookup asks for a front camera, finds no match and
 * fails with "Couldn't start the camera". Treating the external camera as front-facing lets the
 * single available camera match the default request.
 */
object PjCameraInfoIsFrontFacingFingerprint : Fingerprint(
    definingClass = "Lcom/whatsapp/calling/infra/camera/PjCameraInfo;",
    name = "isFrontFacing",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)
