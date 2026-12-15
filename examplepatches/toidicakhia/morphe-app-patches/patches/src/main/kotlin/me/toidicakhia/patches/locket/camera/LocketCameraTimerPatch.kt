package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val TIMER = "Lme/toidicakhia/extension/locket/camera/LocketTimer;"

@Suppress("unused")
val locketCameraTimerPatch = bytecodePatch(
    name = "[Indev] Camera timer",
    description = "[Indev] Adds a countdown timer button in the preview's bottom-right corner. " +
        "Tap to count down (long-press cycles 3/5/10 seconds), then the shutter is tapped " +
        "for you. Controlled by a Locket Extra switch (off by default).",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markCameraTimerPatchApplied()V")
        }

        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $TIMER->apply(Landroid/app/Activity;)V")
        }
    }
}
