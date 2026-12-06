package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

private const val EXTENSION_CLASS = "Lapp/morphe/extension/nicovideo/SwipeFullscreen;"

/**
 * Hold for 2x speed (YouTube-style), via the bundled extension.
 *
 * While the video area is long-pressed, the playback speed is temporarily
 * raised to 2.0x; releasing restores the previous speed. The extension
 * observes touches at the Window level (nothing in the app is replaced)
 * and drives the app's own player core (its speed field + apply method,
 * resolved reflectively by the extension, the same state
 * the app's speed setting writes), so the comment clock, which reads the
 * same speed value, stays in sync. The speed is NOT persisted to the
 * app's settings.
 */
@Suppress("unused")
val holdFor2xSpeedPatch = patch(
    name = "Long press for 2x speed",
    description = "Long press the video-player to play at 2x speed while held.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    extendWith("extensions/extension.mpe")

    execute {
        PlayerFragmentOnResumeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->onPlayerResumeHold(Ljava/lang/Object;)V
            """,
        )
    }
}
