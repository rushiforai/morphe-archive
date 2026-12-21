package app.pyflat.patches.kicker

import app.morphe.patcher.patch.patch
import app.pyflat.util.injectEnumFieldStoreByConstants

@Suppress("unused")
val unlockPurPatch = patch(
    name = "Unlock Pur",
    description = "Unlocks the Pur subscription.",
) {
    compatibleWith(COMPATIBILITY_KICKER)
    execute {
        injectEnumFieldStoreByConstants("KUserImpl;", "PUR", "PUR", "NON_PUR", "PUR_LIMIT_HIT")
    }
}
