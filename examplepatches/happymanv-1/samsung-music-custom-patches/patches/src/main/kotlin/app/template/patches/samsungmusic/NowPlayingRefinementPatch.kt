package app.template.patches.samsungmusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SAMSUNG_MUSIC

private const val NOW_PLAYING_EXTENSION =
    "Lapp/template/extension/NowPlayingRefinementExtension;"

/**
 * Adds reversible visual refinements to Samsung Music's native Now Playing views.
 *
 * This patch is isolated from InlineLyricsPatch: it does not hook the lyrics model,
 * lyrics visibility, player-position callbacks, seek requests, or the lyrics Dialog.
 */
private val nowPlayingRefinementPatch = patch(default = false) {
    compatibleWith(SAMSUNG_MUSIC)
    extendWith("extensions/extension.mpe")

    execute {
        // Capture the original Full Player and host before Samsung finishes scene creation.
        FullPlayerCreateUiFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $NOW_PLAYING_EXTENSION->attachAfter(Ljava/lang/Object;Landroid/view/ViewGroup;)V"
        )

        // Refresh the artwork-derived accent after a track's metadata starts changing.
        FullPlayerMetadataChangedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $NOW_PLAYING_EXTENSION->onTrackChanged(Ljava/lang/Object;)V"
        )

        // Restore the exact native view appearance as the Full Player scene is detached.
        FullPlayerDetachFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $NOW_PLAYING_EXTENSION->detach(Ljava/lang/Object;Landroid/view/ViewGroup;)V"
        )

        // Final cleanup fallback for controller disposal.
        FullPlayerReleaseFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $NOW_PLAYING_EXTENSION->release(Ljava/lang/Object;)V"
        )
    }
}

internal fun nowPlayingRefinementDependency() = nowPlayingRefinementPatch
