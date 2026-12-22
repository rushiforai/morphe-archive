package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT

@Suppress("unused")
val recoveryPatch = patch(
    name = "Recover hidden and deleted content",
    description = "Shows hidden profile activity and optionally recovers deleted comments, accounts and banned communities from Arctic Shift.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(recoveryCorePatch)

    execute {
        installRecoveryBadges()
        installArchiveVoting()
        installRecoveryIndicators()
        installReadOnlyJoin()
        installProfileCommunityRoute()
        enablePatch("recovery")
    }
}
