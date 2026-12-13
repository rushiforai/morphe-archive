package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Shows the Privacy Choices row in Locket settings by publishing
 * `android_privacy_choices_setting_enabled`. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketPrivacyChoicesPatch = bytecodePatch(
    name = "Privacy Choices setting",
    description = "Shows the Privacy Choices row in Locket settings. " +
        "Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markPrivacyChoicesPatchApplied()V")
        }
    }
}
