package app.template.patches.hamrokeyboard.premium

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_NEPALI_KEYBOARD

@Suppress("unused")
val unlockPremiumStickerPacksPatch = patch(
    name = "Unlock premium sticker packs",
    description = "Unlocks premium sticker packs by forcing sticker premium checks to return true.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_NEPALI_KEYBOARD)

    execute {
        StickerPackageIsPremiumFingerprint.method.returnEarly(true)
        AssetBasedStickerPackIsPremiumFingerprint.method.returnEarly(true)
    }
}
