package app.morphe.patches.nicovideo.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patches.nicovideo.ads.AutoPipGateFingerprint
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO

private const val EXTENSION_CLASS = "Lapp/morphe/extension/nicovideo/PipGate;"

/**
 * Enables automatic picture-in-picture when leaving the app (e.g. home
 * gesture), but only while a video is actually playing.
 *
 * The app already implements auto-PiP: PictureInPictureDelegate is
 * created with the player fragment and sets PictureInPictureParams
 * with setAutoEnterEnabled(settingsFlag && notDraggedOutOfMiniPlayer)
 * (Android 13+), and MainProcessActivity.onUserLeaveHint routes to
 * the delegate when the same settings-backed gate returns true
 * (Android 12 and below). Neither path checks the playback state, so
 * simply forcing the settings flag to true makes PiP trigger even
 * when nothing is playing (paused / finished / never started) as
 * long as the player fragment exists.
 *
 * Instead, the gate method now returns the extension's live
 * is-playing state (the fragment's own b0() check, tracked by
 * PipGate), and PipGate keeps the delegate builder's
 * autoEnterEnabled in sync with that state. The stored setting is
 * still bypassed, which is the restriction this patch exists to
 * remove; only the missing playback condition is added.
 * (Auto-PiP also needs the PiP permission / app-op for the app,
 * which a sibling check in the same helper class verifies.)
 */
@Suppress("unused")
val autoPictureInPicturePatch = patch(
    name = "Force PiP mode",
    description = "Automatically enters PiP (Picture-in-Picture) when leaving the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    extendWith("extensions/extension.mpe")

    execute {
        AutoPipGateFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isPlaying()Z
                move-result v0
                return v0
            """,
        )
        PlayerFragmentOnStartFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $EXTENSION_CLASS->onPlayerStart(Ljava/lang/Object;)V
            """,
        )
    }
}
