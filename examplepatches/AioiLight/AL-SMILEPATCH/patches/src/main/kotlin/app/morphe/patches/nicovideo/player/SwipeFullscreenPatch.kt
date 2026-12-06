package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

private const val EXTENSION_CLASS = "Lapp/morphe/extension/nicovideo/SwipeFullscreen;"

/**
 * Swipe to fullscreen (YouTube-style), via the bundled extension.
 *
 * A hook in VideoPlayerFragment.onResume calls the extension, which
 * observes touches at the Window level (nothing in the app is replaced).
 * The current implementation (v9 in the extension) does not fight the
 * app's display-mode flow: a swipe up forces a landscape orientation
 * request and a swipe down a portrait one, and the app's own rotation
 * handling (sensor observer / config change) enters or leaves
 * fullscreen by itself.
 */
@Suppress("unused")
val swipeFullscreenPatch = patch(
    name = "Swipe to fullscreen",
    description = "Swipe up on the video to enter landscape fullscreen. Swipe down to return to portrait.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    extendWith("extensions/extension.mpe")

    execute {
        PlayerFragmentOnResumeFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->onPlayerResume(Ljava/lang/Object;)V
            """,
        )
    }
}
