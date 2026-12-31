package app.markgyoni.patches.beeper.labels

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.FeatureFlagsFingerprint
import app.markgyoni.patches.shared.featureFlagCellWrite
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/LabelsPatch;"

/** Must be the same as SETTING_KEY in LabelsPatch.java. */
private const val SETTING_KEY = "labels"

@Suppress("unused")
val labelsPatch = bytecodePatch(
    name = "Labels",
    description = "Unlock the labels of Beeper Plus.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.PLAN_FEATURES,
            key = SETTING_KEY,
            title = "Labels",
            summary = "Create and use labels without the limit of the free plan",
        )

        // The "labels-v2" flag cell of the account. With the setting on, it stays true, so the app and
        // the free usage counter treat the plan as having unlimited labels.
        val (writeIndex, register) = featureFlagCellWrite("M0")
        FeatureFlagsFingerprint.method.addInstructions(
            writeIndex,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->force(Z)Z
                move-result v$register
            """,
        )
    }
}