package app.markgyoni.patches.beeper.appicon

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.AppIconBadgeFingerprint
import app.markgyoni.patches.shared.FeatureFlagsFingerprint
import app.markgyoni.patches.shared.featureFlagCellWrite
import app.markgyoni.patches.shared.hideAppIconBadgeWhenEnabled
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/markgyoni/extension/beeper/AppIconPatch;"

/** Must be the same as SETTING_KEY in AppIconPatch.java. */
private const val SETTING_KEY = "custom_app_icon"

@Suppress("unused")
val appIconPatch = bytecodePatch(
    name = "App icon",
    description = "Unlock the custom app icons of Beeper Plus.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.PLAN_FEATURES,
            key = SETTING_KEY,
            title = "App icon",
            summary = "Use the custom app icons of the Beeper Plus plan",
        )

        // The "custom-app-icon" flag cell of the account. With the setting on, it stays true, so the
        // app treats the plan as having the custom app icons.
        val (writeIndex, register) = featureFlagCellWrite("i0")
        FeatureFlagsFingerprint.method.addInstructions(
            writeIndex,
            """
                invoke-static { v$register }, $EXTENSION_CLASS->force(Z)Z
                move-result v$register
            """,
        )

        // The Settings row draws a "+ Plus" pill from its badge lambda. Hide that pill while this
        // patch's setting is on; the feature itself stays unlocked by the flag cell above.
        AppIconBadgeFingerprint.method.hideAppIconBadgeWhenEnabled()
    }
}