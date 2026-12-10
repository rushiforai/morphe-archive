package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Caps Locket's default camera photo output at 1440x1920 instead of the
 * sensor's full resolution. In 2.2.0 the resolved photo resolution comes
 * from the native camera config; the shared camera-settings helper lowers
 * anything above the 1920x1440 landscape equivalent, avoiding the
 * full-resolution intermediate bitmap. An explicit smaller config resolution
 * is left untouched.
 */
@Suppress("unused")
val locketPhotoResolutionPatch = bytecodePatch(
    name = "Cap camera photo resolution",
    description = "Caps Locket's default camera photo output at 1440x1920 instead of the " +
        "sensor's full resolution. An explicit camera-config resolution still wins.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markPhotoResolutionPatchApplied()V")
        }
    }
}
