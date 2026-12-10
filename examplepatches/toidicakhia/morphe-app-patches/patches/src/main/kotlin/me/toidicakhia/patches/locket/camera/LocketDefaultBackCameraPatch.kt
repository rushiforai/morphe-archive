package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Adds a "Default to back camera" switch to Locket Extra. The switch defaults
 * to the rear lens. In 2.2.0 the camera screen state carries the facing as a
 * boolean (`frontFacing`); the first state created after launch is rewritten
 * to the back camera while the switch is active, so later flips by the user
 * are left untouched. Pausing Locket Extra restores the stock front camera.
 */
@Suppress("unused")
val locketDefaultBackCameraPatch = bytecodePatch(
    name = "Default to back camera",
    description = "Starts the camera with the rear lens when Locket opens. A Locket Extra " +
        "switch can start with the front camera instead.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markBackCameraPatchApplied()V")
        }

        // p4 is the `frontFacing` constructor parameter (this=p0, phase=p1,
        // mode=p2, bindingGeneration=p3, frontFacing=p4).
        LocketCameraStateInitFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p4}, $SETTINGS->applyDefaultFacing(Z)Z
                    move-result p4
                """.trimIndent()
            )
        }
    }
}
