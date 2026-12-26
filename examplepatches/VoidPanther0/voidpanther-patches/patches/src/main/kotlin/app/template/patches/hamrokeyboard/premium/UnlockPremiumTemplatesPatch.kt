package app.template.patches.hamrokeyboard.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val unlockPremiumTemplatesPatch = patch(
    name = "Unlock premium message templates",
    description = "Unlocks premium message templates by forcing the premium flag check to return true.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        TemplateMessageIsPremiumFingerprint.method.returnEarly(true)
    }
}
