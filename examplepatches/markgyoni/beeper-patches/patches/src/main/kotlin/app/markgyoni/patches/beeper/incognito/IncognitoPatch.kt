package app.markgyoni.patches.beeper.incognito

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.FeatureFlagsFingerprint
import app.markgyoni.patches.shared.IncognitoSectionFingerprint
import app.markgyoni.patches.shared.featureFlagCellWrite
import app.markgyoni.patches.shared.hideIncognitoSectionBadge
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/IncognitoPatch;"

/** Must be the same as SETTING_KEY in IncognitoPatch.java. */
private const val SETTING_KEY = "incognito_mode"

@Suppress("unused")
val incognitoPatch = bytecodePatch(
    name = "Incognito",
    description = "Unlock the incognito mode of Beeper Plus.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.PLAN_FEATURES,
            key = SETTING_KEY,
            title = "Incognito mode",
            summary = "Read chats in incognito mode without the limit of the free plan",
        )

        // The "stealth-mode" flag cell of the account. With the setting on, it stays true, so the app
        // and the free usage counter treat the plan as having incognito mode.
        val (writeIndex, register) = featureFlagCellWrite("v0")
        FeatureFlagsFingerprint.method.addInstructions(
            writeIndex,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->force(Z)Z
                move-result v$register
            """,
        )

        // The Incognito section header draws a "+ Plus" pill from a hard-coded boolean. Hide that
        // pill while this patch's setting is on; the feature itself stays unlocked by the flag cell
        // above.
        IncognitoSectionFingerprint.method.hideIncognitoSectionBadge()
    }
}