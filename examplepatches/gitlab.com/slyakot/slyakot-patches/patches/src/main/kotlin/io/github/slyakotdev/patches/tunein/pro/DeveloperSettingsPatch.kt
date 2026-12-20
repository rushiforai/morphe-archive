package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

@Suppress("unused")
val developerSettingsPatch = patch(
    name = "Unlock developer settings",
    description = "Unlocks TuneIn's hidden Developer Settings section at the bottom of " +
        "Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API " +
        "monitor, partner-setting overrides, and stream/device diagnostics).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        EnableDevPrefsFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x1
                return t0
            """,
        )
    }
}
