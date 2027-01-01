package io.github.slyakotdev.patches.tunein.pro

import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.tunein.misc.PatchSetting
import io.github.slyakotdev.patches.tunein.misc.addPatchSwitch
import io.github.slyakotdev.patches.tunein.misc.patchSettingsPatch
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

@Suppress("unused")
val developerSettingsPatch = patch(
    name = "Unlock developer settings",
    description = "Adds a \"Developer settings\" switch (off by default) to Settings → Patch settings. " +
        "It shows TuneIn's hidden Developer Settings section at the bottom of " +
        "Settings (AB Test Settings, Scrollable Now Playing toggle, on-device HTTP API " +
        "monitor, partner-setting overrides, and stream/device diagnostics).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    dependsOn(patchSettingsPatch)

    execute {
        // The switch drives TuneIn's own `enableDevPrefs` flag, so its code needs no hook.
        addPatchSwitch(
            setting = PatchSetting.DEVELOPER,
            title = "Developer settings",
            summary = "Show TuneIn's hidden developer options at the bottom of this screen",
            defaultValue = false,
        )
    }
}
