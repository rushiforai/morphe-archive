package app.template.patches.hamrokeyboard.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val unlockPremiumThemesPatch = patch(
    name = "Unlock premium keyboard themes",
    description = "Unlocks premium keyboard themes by forcing the theme premium flag check to return true.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        ThemeIsPremiumFingerprint.method.returnEarly(true)
    }
}
