/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.acalendar.premium

import app.fyfix.patches.acalendar.shared.Constants.COMPATIBILITY_ACALENDAR
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockPlusPatch = patch(
    name = "Unlock aCalendar+",
    description = "Unlocks public holidays, color schemes, business features and tasks, and removes ads.",
) {
    compatibleWith(COMPATIBILITY_ACALENDAR)

    execute {
        IsPlusFingerprint.method.returnEarly(true)
    }
}
