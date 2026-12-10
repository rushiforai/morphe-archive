package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Adds a "Fast camera shutter" switch to Locket Extra. The switch defaults to
 * fast preview-frame capture; turning it off keeps Locket's resolved capture
 * mode. The shared camera-settings helper clears the resolved `preferStill`
 * flag while the switch is on, so the fast snapshot path is selected and
 * Locket's fetched camera config cannot override the switch.
 */
@Suppress("unused")
val locketFastCameraPatch = bytecodePatch(
    name = "Faster camera shutter",
    description = "Adds a Locket Extra switch between fast preview-frame capture and a full " +
        "photo. The switch overrides Remote Config camera flags; fast capture may miss " +
        "focus/exposure and loses HDR or low-light quality.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketCameraSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markFastCameraPatchApplied()V")
        }
    }
}
