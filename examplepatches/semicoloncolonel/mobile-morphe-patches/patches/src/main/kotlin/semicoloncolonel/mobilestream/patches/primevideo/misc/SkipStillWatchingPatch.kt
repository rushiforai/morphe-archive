package semicoloncolonel.mobilestream.patches.primevideo.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.primevideo.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// Prime Video asks "Are you still watching?" after a stretch of playback with
// no touch. AreYouStillWatchingInteractionTracker times the idle stretch:
// while a title plays, both player stacks (the aavpui feature and the XP
// feature) poll checkAndResetIfThresholdExceeded() on every time update, and
// when it returns true they call Companion.trySetPending(), which turns off
// autoplay and marks the prompt as pending. The Next Up delegates then read
// Companion.isPending() to show the prompt at the end of the episode instead
// of playing the next one.
//
// Both methods are made to return false, so the idle stretch never counts as
// exceeded, nothing is marked pending, and autoplay is left as the user set
// it. The tracker and its callers keep their names in Prime Video builds.

private const val TRACKER =
    "Lcom/amazon/avod/aavpui/feature/areyoustillwatching/AreYouStillWatchingInteractionTracker;"

internal object ThresholdExceededFingerprint : Fingerprint(
    definingClass = TRACKER,
    name = "checkAndResetIfThresholdExceeded",
    returnType = "Z",
    parameters = listOf(),
)

internal object TrySetPendingFingerprint : Fingerprint(
    definingClass = "Lcom/amazon/avod/aavpui/feature/areyoustillwatching/AreYouStillWatchingInteractionTracker\$Companion;",
    name = "trySetPending",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val skipStillWatchingPatch = bytecodePatch(
    name = "Skip Are you still watching (experimental)",
    description = "Stops Prime Video from pausing autoplay to ask whether you are still watching. " +
        "Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(renameSharedPermissionsPatch)

    execute {
        listOf(ThresholdExceededFingerprint, TrySetPendingFingerprint).forEach {
            it.method.returnEarly(
                """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }
    }
}
