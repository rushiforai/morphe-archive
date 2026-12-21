package app.pyflat.patches.kicker

import app.morphe.patcher.patch.patch
import app.pyflat.util.injectEnumFieldStoreByConstants

@Suppress("unused")
val unlockPlusPatch = patch(
    name = "Unlock Plus",
    description = "Unlocks the Plus subscription.",
) {
    compatibleWith(COMPATIBILITY_KICKER)
    execute {
        injectEnumFieldStoreByConstants("KUserImpl;", "PLUS", "PLUS", "NON_PLUS", "PLUS_LIMIT_HIT")
    }
}
