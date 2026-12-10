package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Adds decorative caption cards with emoji, gradient colours and text
 * colours (Fit check, Coffee run, Weekend, Good vibes and more) to the
 * caption picker, as an extra section of the native overlay catalog.
 */
@Suppress("unused")
val locketPresetCaptionsPatch = bytecodePatch(
    name = "Extra caption presets",
    description = "Adds decorative caption cards with emoji, gradient colours and text " +
        "colours (Fit check, Coffee run, Weekend, Good vibes and more) to the caption picker.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markPresetCaptionsPatchApplied()V")
        }
    }
}
