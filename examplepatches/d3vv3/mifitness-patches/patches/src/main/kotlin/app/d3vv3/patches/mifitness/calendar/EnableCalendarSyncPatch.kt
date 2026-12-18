package app.d3vv3.patches.mifitness.calendar

import app.d3vv3.patches.mifitness.login.fixLoginPatch
import app.d3vv3.patches.mifitness.shared.Constants.COMPATIBILITY_MI_FITNESS
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val enableCalendarSyncPatch = patch(
    name = "Enable calendar sync",
    description = "Enables syncing the phone calendar to the watch on phones that are not made by Xiaomi.",
) {
    compatibleWith(COMPATIBILITY_MI_FITNESS)

    dependsOn(fixLoginPatch)

    execute {
        // Used by both the settings toggle and the sync engine. Otherwise only some phone brands are allowed.
        IsCalendarSyncAndroidVersionFingerprint.method.returnEarly(true)
    }
}
