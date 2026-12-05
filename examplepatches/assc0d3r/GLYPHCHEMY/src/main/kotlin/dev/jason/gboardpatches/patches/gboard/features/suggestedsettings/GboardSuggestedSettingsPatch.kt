package dev.jason.gboardpatches.patches.gboard.features.suggestedsettings

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.applyPreferenceValuesFingerprint
import dev.jason.gboardpatches.patches.gboard.shared.callAtAppStart
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSuggestedSettingsPatch = bytecodePatch(
    name = "Suggested Settings",
    description = "Seeds Gboard's suggested defaults once: flick keys for symbols, touch & hold " +
        "keys for numbers, the suggestion strip, grammar check and smart replies on, blocking " +
        "offensive words and word suggestions off. Each value is written only while it is unset, " +
        "so changing one in Gboard's own settings sticks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        applyPreferenceValuesFingerprint().method.callAtAppStart(
            "Ldev/jason/gboardpatches/extension/prefs/SuggestedSettings;->apply(Landroid/content/Context;)V"
        )
    }
}
