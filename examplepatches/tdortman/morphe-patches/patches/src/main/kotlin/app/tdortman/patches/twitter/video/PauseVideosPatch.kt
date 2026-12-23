package app.tdortman.patches.twitter.video

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER
import com.android.tools.smali.dexlib2.Opcode

private const val EXTENSION_CLASS = "Lapp/tdortman/extension/twitter/PauseVideosPatch;"
private const val MAIN_ACTIVITY_CLASS = "Lcom/x/android/main/MainActivity;"

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal object MainActivityOnPictureInPictureModeChangedFingerprint : Fingerprint(
    definingClass = MAIN_ACTIVITY_CLASS,
    name = "onPictureInPictureModeChanged",
    returnType = "V",
    parameters = listOf("Z", "Landroid/content/res/Configuration;"),
)

/**
 * The method of the app that pauses a video player. Before it pauses, it looks up the state the app
 * keeps for each video player, and clears the "paused, resume later" flag of that state.
 */
internal object PauseVideoPlayerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(type = "Ljava/util/WeakHashMap;", opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = "Ljava/util/WeakHashMap;", name = "get"),
        fieldAccess(type = "Z", opcode = Opcode.IPUT_BOOLEAN),
        methodCall(
            definingClass = "Landroidx/media3/common/",
            name = "pause",
            opcode = Opcode.INVOKE_INTERFACE,
        ),
    ),
)

/** BasePlayer.isPlaying() of Media3. */
internal object BasePlayerIsPlayingFingerprint : Fingerprint(
    definingClass = "Landroidx/media3/common/",
    name = "isPlaying",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        // Player.STATE_READY
        literal(3),
        // Player.getPlayWhenReady()
        methodCall(parameters = listOf(), returnType = "Z", opcode = Opcode.INVOKE_INTERFACE),
    ),
)

/** BasePlayer.pause() of Media3. */
internal object BasePlayerPauseFingerprint : Fingerprint(
    classFingerprint = BasePlayerIsPlayingFingerprint,
    name = "pause",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        // Player.setPlayWhenReady(boolean)
        methodCall(parameters = listOf("Z"), returnType = "V", opcode = Opcode.INVOKE_INTERFACE),
    ),
)

private fun extensionMethodFingerprint(name: String) = Fingerprint(definingClass = EXTENSION_CLASS, name = name)

@Suppress("unused")
val pauseVideosPatch = patch(
    name = "Pause videos when leaving the app",
    description = "Pauses videos as soon as the app leaves the foreground, " +
        "instead of about a second later. Videos in picture-in-picture keep playing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    extendWith("extensions/twitter.mpe")

    execute {
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->registerActivity(Landroid/app/Activity;)V",
        )

        MainActivityOnPictureInPictureModeChangedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, $EXTENSION_CLASS->onPictureInPictureModeChanged(Z)V",
        )

        // The extension cannot name the obfuscated classes and methods of the app,
        // so the code of its methods that use them is written here.
        val (playerStatesField, _, isPausedToResumeField, pause) =
            PauseVideoPlayerFingerprint.instructionMatches
        val playerStates = playerStatesField.fieldReference
        val isPausedToResume = isPausedToResumeField.fieldReference
        val player = pause.methodReference.definingClass
        val getPlayWhenReady = BasePlayerIsPlayingFingerprint.instructionMatches.last().methodReference
        val setPlayWhenReady = BasePlayerPauseFingerprint.instructionMatches.last().methodReference

        extensionMethodFingerprint("getVideoPlayers").method.addInstructions(
            0,
            """
                sget-object t0, $playerStates
                invoke-virtual { t0 }, Ljava/util/WeakHashMap;->keySet()Ljava/util/Set;
                move-result-object t0
                invoke-interface { t0 }, Ljava/util/Set;->toArray()[Ljava/lang/Object;
                move-result-object t0
                return-object t0
            """,
        )

        extensionMethodFingerprint("pauseIfPlaying").method.addInstructions(
            0,
            """
                check-cast p0, $player
                invoke-interface { p0 }, $getPlayWhenReady
                move-result t0
                if-eqz t0, :not_playing
                sget-object t0, $playerStates
                invoke-virtual { t0, p0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object t0
                check-cast t0, ${isPausedToResume.definingClass}
                const/4 t1, 0x1
                iput-boolean t1, t0, $isPausedToResume
                invoke-interface { p0 }, ${pause.methodReference}
                return t1
                :not_playing
                const/4 t0, 0x0
                return t0
            """,
        )

        extensionMethodFingerprint("resumeIfStillPaused").method.addInstructions(
            0,
            """
                sget-object t0, $playerStates
                invoke-virtual { t0, p0 }, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object t0
                check-cast t0, ${isPausedToResume.definingClass}
                iget-boolean t1, t0, $isPausedToResume
                if-eqz t1, :not_paused
                const/4 t1, 0x0
                iput-boolean t1, t0, $isPausedToResume
                check-cast p0, $player
                const/4 t1, 0x1
                invoke-interface { p0, t1 }, $setPlayWhenReady
                :not_paused
                return-void
            """,
        )
    }
}
