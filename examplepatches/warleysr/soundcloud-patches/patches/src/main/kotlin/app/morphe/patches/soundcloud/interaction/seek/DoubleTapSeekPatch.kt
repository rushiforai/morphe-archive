/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.soundcloud.interaction.seek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patches.soundcloud.shared.Constants.COMPATIBILITY_SOUNDCLOUD
import app.morphe.util.getReference
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/soundcloud/patches/DoubleTapSeekPatch;"

@Suppress("unused")
val doubleTapSeekPatch = bytecodePatch(
    name = "Double-tap to seek",
    description = "Adds YouTube-style double-tap on the left/right side of the player to rewind or fast-forward, accumulating time on consecutive taps."
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)

    extendWith("extensions/soundcloud.mpe")

    val seekSeconds by intOption(
        key = "seekSeconds",
        default = 10,
        title = "Seek duration (seconds)",
        description = "Number of seconds to rewind or fast-forward per tap.",
        required = true
    )

    execute {
        // 1. Apply configured seek step duration (default 10s).
        val configuredSeconds = (seekSeconds ?: 10).coerceAtLeast(1)
        if (configuredSeconds != 10) {
            Fingerprint(
                definingClass = EXTENSION_CLASS,
                name = "getSeekSeconds",
                returnType = "I"
            ).method.returnEarly(configuredSeconds)
        }

        // 2. Resolve PlaySessionController field on TrackPagePresenter and its seekTo(long) method.
        val playSessionControllerField = TrackPageSeekLambdaFingerprint.instructionMatches[0].getFieldAccessed()
        val seekMethod = TrackPageSeekLambdaFingerprint.instructionMatches[1].instruction.getReference<MethodReference>()!!

        // 3. Patch DoubleTapSeekPatch.invokeSeek(Object, long) to call PlaySessionController.seekTo(long).
        Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = "invokeSeek",
            parameters = listOf("Ljava/lang/Object;", "J"),
            returnType = "V"
        ).method.addInstructions(
            0,
            """
                check-cast p0, $PLAY_SESSION_CONTROLLER_CLASS
                invoke-interface { p0, p1, p2 }, $seekMethod
                return-void
            """
        )

        // 3b. Patch DoubleTapSeekPatch.extractPlaySessionController(Object) to read the
        //     PlaySessionController field from TrackPagePresenter without using extra registers in i().
        Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = "extractPlaySessionController",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "Ljava/lang/Object;"
        ).method.addInstructions(
            0,
            """
                check-cast p0, $TRACK_PAGE_PRESENTER_CLASS
                iget-object p0, p0, $playSessionControllerField
                return-object p0
            """
        )

        // 4. Resolve PlayState.isPlaying() (c()Z) and PlayState.speed() (b()F), and patch
        //    DoubleTapSeekPatch.extractAndUpdatePlayState(Object).
        val playStateIsPlayingMethod =
            TrackPageExtensionsToPlaybackStateInputFingerprint.instructionMatches[1].instruction.getReference<MethodReference>()!!
        val playStateSpeedMethod = PlayStateSpeedMethodFingerprint.method

        Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = "extractAndUpdatePlayState",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V"
        ).method.addInstructions(
            0,
            """
                check-cast p0, $PLAY_STATE_CLASS
                invoke-interface { p0 }, $PLAY_STATE_CLASS->getPosition()J
                move-result-wide v0
                invoke-interface { p0 }, $PLAY_STATE_CLASS->getDuration()J
                move-result-wide v2
                invoke-interface { p0 }, $PLAY_STATE_CLASS->getCreatedAt()J
                move-result-wide v4
                invoke-interface { p0 }, $playStateIsPlayingMethod
                move-result v6
                invoke-interface { p0 }, $playStateSpeedMethod
                move-result v7
                invoke-static/range { v0 .. v7 }, $EXTENSION_CLASS->onPlayStateChanged(JJJZF)V
                return-void
            """
        )

        // 5. Hook TrackPagePresenter.c(View, PlayState, boolean) to keep live playback position synced.
        TrackPagePresenterUpdatePlayStateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p2 .. p3 }, $EXTENSION_CLASS->onPlayState(Ljava/lang/Object;Z)V"
        )

        // 6. Hook DefaultPlaySessionStateProvider.g(PlayStateCompatWrapper) for global playback updates.
        DefaultPlaySessionStateUpdateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->onPlayStateActive(Ljava/lang/Object;)V"
        )

        // 7. Hook TrackPagePresenter.i(View, PlayerItem) right after view.setOnClickListener(this)
        //    to attach our double-tap touch handler to PlayerTrackArtworkView (zero extra registers).
        TrackPagePresenterBindViewFingerprint.let { match ->
            val setClickMatch = match.instructionMatches[2]
            val setClickInstruction = setClickMatch.instruction as FiveRegisterInstruction
            val viewReg = setClickInstruction.registerC
            val listenerReg = setClickInstruction.registerD
            val insertIndex = setClickMatch.index + 1

            match.method.addInstruction(
                insertIndex,
                "invoke-static { v$viewReg, v$listenerReg }, $EXTENSION_CLASS->setupArtworkView(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)V"
            )
        }
    }
}
