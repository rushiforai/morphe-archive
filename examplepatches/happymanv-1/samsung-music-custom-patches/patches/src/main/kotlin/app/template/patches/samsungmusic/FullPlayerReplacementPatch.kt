package app.template.patches.samsungmusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SAMSUNG_MUSIC

private const val FULL_PLAYER_REPLACEMENT_EXTENSION =
    "Lapp/template/extension/FullPlayerReplacementExtension;"

/**
 * Replaces the native Full Player content area while preserving Samsung's real
 * action views, SeekBar, controller, playback engine, media session and lyrics.
 *
 * The native top toolbar and all original control/SeekBar parent relationships
 * remain unchanged. Independent custom mirrors forward clicks and seeking to the
 * OEM views so Samsung's own listeners and playback state remain authoritative.
 */
@Suppress("unused")
val fullPlayerReplacementPatch = patch(
    name = "Redesigned Full Player",
    description = "Modern Full Player with dynamic album-art colors, synced inline lyrics, floating hearts animation, and rounded glass controls.",
    default = true
) {
    compatibleWith(SAMSUNG_MUSIC)
    dependsOn(inlineSyncedLyricsDependency())
    dependsOn(fullPlayerLayoutDependency())
    dependsOn(nowPlayingRefinementDependency())
    extendWith("extensions/extension.mpe")

    execute {
        // Exact target for Samsung Music 16.2.46.0:
        // FullPlayer.k.d(ViewGroup, SamsungAnalytics) with p0=this and p1=sceneHost.
        // attachAfter() emits SMusicFP/HOOK_FIRED before attempting any view lookup.
        FullPlayerCreateUiFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $FULL_PLAYER_REPLACEMENT_EXTENSION->attachAfter(Ljava/lang/Object;Landroid/view/ViewGroup;)V"
        )

        FullPlayerMetadataChangedFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0, p1 }, $FULL_PLAYER_REPLACEMENT_EXTENSION->onMetadata(Ljava/lang/Object;Ljava/lang/Object;)V
                invoke-static { p0 }, $FULL_PLAYER_REPLACEMENT_EXTENSION->onTrackChanged(Ljava/lang/Object;)V
            """.trimIndent()
        )

        FullPlayerPlaybackStateChangedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $FULL_PLAYER_REPLACEMENT_EXTENSION->onPlaybackStateChanged(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        FullPlayerDetachFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $FULL_PLAYER_REPLACEMENT_EXTENSION->detach(Ljava/lang/Object;Landroid/view/ViewGroup;)V"
        )

        FullPlayerReleaseFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $FULL_PLAYER_REPLACEMENT_EXTENSION->release(Ljava/lang/Object;)V"
        )
    }
}
