package app.voidhack.patches.applemusic.audio

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.voidhack.patches.applemusic.shared.appleMusicBytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicCompatibility
import app.voidhack.patches.applemusic.shared.appleMusicPlaybackExtension
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SERVICE = "Lcom/apple/android/music/player/MediaPlaybackService;"
private const val PLAYBACK = "Lcom/apple/android/music/playback/"
private const val CONTROLLER = "${PLAYBACK}controller/MediaPlayerController;"
private const val PLAYER = "${PLAYBACK}player/MediaPlayer;"
private const val FORWARDER = "${PLAYBACK}player/ForwardingMediaPlayer;"
private const val PROVIDER = "${PLAYBACK}queue/PlaybackQueueItemProvider;"
private const val CAST = "Lcom/apple/android/music/player/mediarouter/cast/CastMediaPlayerController;"
private const val BACKGROUND = "Lapp/voidhack/extension/applemusic/playback/BackgroundPlayback;"

@Suppress("unused")
val backgroundPlaybackPatch = appleMusicBytecodePatch(
    name = "Keep playing after closing",
    description = "Keeps music playing when you swipe Apple Music away from recent apps.",
    default = false,
) {
    category("Audio & Playback")
    dependsOn(appleMusicPlaybackExtension)

    compatibleWith(appleMusicCompatibility)

    execute {
        val local = mutableClassDefBy("${PLAYBACK}controller/LocalMediaPlayerController;")
        fun controllerMethod(name: String, vararg parameters: String) = local.methods.single {
            it.name == name && it.parameterTypes == parameters.toList() && it.returnType == "V"
        }.also { check(checkNotNull(it.implementation).registerCount <= 16) }

        // Protect the interval before the controller processes the posted command.
        controllerMethod("play").addInstruction(0, "invoke-static {p0}, $BACKGROUND->playRequested(Ljava/lang/Object;)V")
        controllerMethod("prepare", PROVIDER, "I", "Z", "I").addInstruction(
            0, "invoke-static {p0, p1, p3}, $BACKGROUND->prepare(Ljava/lang/Object;Ljava/lang/Object;Z)V",
        )
        for (name in listOf("pause", "stop", "release")) {
            controllerMethod(name).addInstruction(0, "invoke-static {p0}, $BACKGROUND->clear(Ljava/lang/Object;)V")
        }

        // Focus regain bypasses the public play command, even if another play is queued.
        val focus = controllerMethod("handleAudioFocusChange", "I")
        val resume = focus.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == "${local.type}->playInternal()V"
        }
        check(resume >= 0)
        focus.addInstruction(resume, "invoke-static {p0}, $BACKGROUND->resumingOnFocusGain(Ljava/lang/Object;)V")
        focus.addInstruction(0, "invoke-static {p0, p1}, $BACKGROUND->audioFocusChanged(Ljava/lang/Object;I)V")

        // Only autoplay preparation requests focus.
        val prepare = controllerMethod("prepareInternal", PROVIDER, "I", "Z", "I")
        for (start in listOf(controllerMethod("playInternal"), prepare)) {
            val result = start.instructions.indexOfFirst {
                (it as? ReferenceInstruction)?.reference.toString() == "${local.type}->requestAudioFocus()Z"
            } + 1
            check(result > 0 && start.instructions[result].opcode == Opcode.MOVE_RESULT &&
                start.instructions[result + 1].opcode == Opcode.IF_EQZ)
            val granted = (start.instructions[result] as OneRegisterInstruction).registerA
            start.addInstruction(result + 1, "invoke-static {p0, v$granted}, $BACKGROUND->focusResult(Ljava/lang/Object;Z)V")
        }

        // In 7.1 the wrapper reports Media3 events as itself, but Media2 sends its own
        // callbacks even after the handoff has paused it. Resolve the sender on the player thread.
        val forwarder = classDefByOrNull(FORWARDER)
        val unwrap = if (forwarder == null) "" else {
            val media3 = forwarder.methods.single { it.name == "access\$getMedia3Active\$p" }
            val media2 = forwarder.methods.single { it.name == "access\$getMedia2Player\$p" }
            """
                instance-of v1, v0, $FORWARDER
                if-eqz v1, :resolved
                check-cast v0, $FORWARDER
                invoke-static {v0}, $media3
                move-result-object v1
                invoke-virtual {v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z
                move-result v1
                if-nez v1, :resolved
                invoke-static {v0}, $media2
                move-result-object v0
                :resolved
            """
        }
        val changed = controllerMethod("onPlaybackStateChanged", PLAYER, "I", "I")
        check(changed.implementation!!.registerCount >= 6)
        changed.addInstructionsWithLabels(0, """
            iget-object v0, p0, ${local.type}->player:$PLAYER
            $unwrap
            invoke-interface {p1}, $PLAYER->getPlaybackState()I
            move-result v1
            invoke-static {p0, p1, v0, p3, v1}, $BACKGROUND->stateChanged(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;II)V
        """)

        val error = controllerMethod("onPlayerError", PLAYER, "${PLAYBACK}model/MediaPlayerException;")
        val retry = error.instructions.indexOfFirst {
            (it as? ReferenceInstruction)?.reference.toString() == "${local.type}->retryInternal()Z"
        }
        check(retry >= 0 && error.instructions[retry + 1].opcode == Opcode.MOVE_RESULT &&
            error.instructions[retry + 2].opcode == Opcode.IF_EQZ && error.instructions[retry + 3].opcode == Opcode.RETURN_VOID)
        // Both non-retried paths jump to the eventHandler load. Keep its branch labels.
        val report = retry + 4
        val handler = error.instructions[report]
        check(handler.opcode == Opcode.IGET_OBJECT &&
            (handler as ReferenceInstruction).reference.toString() == "${local.type}->eventHandler:Landroid/os/Handler;")
        error.replaceInstruction(report, "invoke-virtual {p0}, ${local.type}->getPlaybackState()I")
        error.addInstructions(report + 1, """
            move-result p1
            invoke-static {p0, p1, p2}, $BACKGROUND->playerError(Ljava/lang/Object;ILjava/lang/Throwable;)V
        """)
        error.addInstruction(report + 3, handler)
        error.addInstruction(retry + 3, "invoke-static {p0}, $BACKGROUND->retrySucceeded(Ljava/lang/Object;)V")

        val method = mutableClassDefBy(SERVICE).methods.single {
            it.name == "onTaskRemoved" && it.parameterTypes == listOf("Landroid/content/Intent;") && it.returnType == "V"
        }
        val body = checkNotNull(method.implementation)
        check(body.registerCount in 3..16) { "Expected a free v0 and low parameter registers in onTaskRemoved" }
        val code = body.instructions
        val cast = code.indexOfFirst {
            it.opcode == Opcode.INSTANCE_OF && (it as ReferenceInstruction).reference.toString() == CAST
        }
        check(cast > 0 && code[cast + 1].opcode == Opcode.IF_NEZ) { "Missing Cast guard in onTaskRemoved" }
        val load = code[cast - 1]
        val test = code[cast] as TwoRegisterInstruction
        check(test.registerA != 0 && load.opcode == Opcode.IGET_OBJECT &&
            (load as TwoRegisterInstruction).registerA == test.registerB &&
            ((load as ReferenceInstruction).reference as FieldReference).type == CONTROLLER)

        // The Cast test overwrites the controller. Save it across the test, then restore
        // the null in v0 used by the original handler's exception path.
        method.addInstructionsWithLabels(cast + 2, """
            invoke-static {p0, v0}, $BACKGROUND->keepPlaying(Landroid/content/Context;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :original
            return-void
            :original
            const/4 v0, 0x0
        """)
        method.addInstruction(cast, "move-object v0, v${test.registerB}")
        enableSettingsEntry("backgroundPlayback")
    }
}
