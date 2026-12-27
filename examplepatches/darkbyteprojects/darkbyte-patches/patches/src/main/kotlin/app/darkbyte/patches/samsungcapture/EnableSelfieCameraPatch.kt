package app.darkbyte.patches.samsungcapture

import app.darkbyte.patches.shared.Constants.SAMSUNG_CAPTURE_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch

private const val SCREEN_RECORDER_UTILS = "Lcom/samsung/android/app/smartcapture/screenrecorder/util/ScreenRecorderUtils;"

private val selfieCameraLogicPatch = patch(
    description = "Forces ScreenRecorderUtils.isPipSupported to return true to enable the selfie camera (profile) overlay button.",
) {
    dependsOn(enableNonOneUiPatch)

    execute {
        val utilsClass = mutableClassDefByOrNull(SCREEN_RECORDER_UTILS)
            ?: throw PatchException("$SCREEN_RECORDER_UTILS not found")
        val isPipSupported = utilsClass.methods.firstOrNull {
            it.name == "isPipSupported" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: throw PatchException("ScreenRecorderUtils.isPipSupported not found")

        isPipSupported.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}

@Suppress("unused")
val enableSelfieCameraPatch = patch(
    name = "Unlock selfie camera",
    description = "Unlocks the selfie camera button on the screen recording floating toolbar.",
    default = false,
) {
    compatibleWith(SAMSUNG_CAPTURE_COMPATIBILITY)
    dependsOn(selfieCameraLogicPatch)
    extendWith(SAMSUNG_CAPTURE_EXTENSION)
}
