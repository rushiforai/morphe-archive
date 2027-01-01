package io.github.slyakotdev.patches.tunein.misc

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

@Suppress("unused")
val keepScreenOnPatch = patch(
    name = "Keep screen on in player",
    description = "Adds a \"Keep screen on in player\" switch (off by default) to Settings → Patch " +
        "settings. It stops the screen from turning off while the full-screen player is open.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    dependsOn(patchSettingsPatch)

    execute {
        // TuneInSettings sets the window flag from its activity callbacks.
        addPatchSwitch(
            setting = PatchSetting.KEEP_SCREEN_ON,
            title = "Keep screen on in player",
            summary = "Stop the screen from turning off while the full-screen player is open",
            defaultValue = false,
        )
    }
}
