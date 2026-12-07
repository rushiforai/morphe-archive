/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.quitzilla.premium

import app.fyfix.patches.quitzilla.shared.Constants.COMPATIBILITY_QUITZILLA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium features and removes ads.",
) {
    compatibleWith(COMPATIBILITY_QUITZILLA)

    execute {
        LocalPremiumStatusFingerprint.method.returnEarly(true)
    }
}
