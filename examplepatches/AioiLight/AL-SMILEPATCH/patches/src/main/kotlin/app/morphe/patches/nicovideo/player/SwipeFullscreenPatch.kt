package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

private const val EXTENSION_CLASS = "Lapp/morphe/extension/nicovideo/SwipeFullscreen;"

/**
 * Swipe to fullscreen (YouTube-style), via the bundled extension.
 *
 * A hook in VideoPlayerFragment.onResume calls the extension, which finds
 * the player view's ComposeView and installs a non-consuming touch
 * listener. v2 drives the app's own display-mode routines instead of
 * requesting an orientation directly (which the app's controller could
 * override): swipe up calls the mode controller ec6.c(LANDSCAPE_FULLSCREEN),
 * swipe down calls the fragment's own H0() ("Switch to portrait"), so the
 * layout state, system bars, sensor observer and orientation flow all stay
 * consistent with the app's state machine.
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
