package app.gngpatch.patches.oqee.seek

import app.gngpatch.patches.oqee.shared.Constants.COMPATIBILITY_OQEE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * The ad breaks of TV channels are part of the video stream, so they cannot be removed.
 * The app only prevents seeking while the playback position is inside one of them.
 */
@Suppress("unused")
val allowSeekingDuringAdsPatch = patch(
    name = "Allow seeking during ads",
    description = "Allows skipping the ad breaks of TV channels when watching with a delay, " +
        "in start over or in recordings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OQEE)

    execute {
        SeekStateCanSeekFingerprint.method.returnEarly(true)
        SeekStateV2CanSeekFingerprint.method.returnEarly(true)
    }
}
