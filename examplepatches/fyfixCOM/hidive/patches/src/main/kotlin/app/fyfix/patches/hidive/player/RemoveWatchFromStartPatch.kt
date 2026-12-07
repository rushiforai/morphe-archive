package app.fyfix.patches.hidive.player

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.IsWatchFromStartMarkerEnabledFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * The player shows a "Watch from start" button when playback resumes inside
 * the marker's time range, as long as its toggle is on. The app turns the
 * toggle on for every player it creates.
 *
 * The toggle is also read through UiManagerConfigToggles, but this method is
 * the only reader on the path that resolves the button, so returning false
 * here is enough and leaves the skip markers for intros and credits working.
 */
@Suppress("unused")
val removeWatchFromStartPatch = patch(
    name = "Remove 'Watch from start' prompt",
    description = "Removes the 'Watch from start' button that the player shows when an episode " +
        "is resumed, so playback simply continues from where it was left. The skip buttons " +
        "for intros, credits and recaps are not affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        IsWatchFromStartMarkerEnabledFingerprint.method.returnEarly(false)
    }
}
