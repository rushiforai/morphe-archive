package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.requireLowRegisters
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.requireLocals
import io.github.jordanwoodson.patches.shared.thisRegister

private const val KICK_RECONNECT = "Lio/github/jordanwoodson/extension/shared/kick/KickReconnect;"

private const val PLAYBACK_EXCEPTION = "Landroidx/media3/common/PlaybackException;"
private const val ERROR_CODE_BEHIND_LIVE_WINDOW = 1002

@Suppress("unused")
val reconnectPatch = bytecodePatch(
    name = "Reconnect after an outage",
    description = "Keeps a stream or video open while the network is gone and plays on when it returns.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        // if (currentError != null && errorCount > minRetryCount) throw currentError;
        LoadTaskErrorFingerprint.kickMatch("Loader.LoadTask.maybeThrowError").method.apply {
            if (classDefBy(LOAD_TASK).fields.none { it.name == "currentError" && it.type == "Ljava/io/IOException;" }) {
                throw PatchException("Kick: Media3's load task has no currentError")
            }
            requireLocals(1)
            val task = thisRegister()
            val allowed = argumentRegister(0, "I")
            requireLowRegisters("Media3's load task", task, allowed)
            addInstructions(0, """
                iget-object v0, v$task, $LOAD_TASK->currentError:Ljava/io/IOException;
                ${invokeStatic("$KICK_RECONNECT->failuresAllowed(Ljava/io/IOException;I)I", 0, allowed)}
                move-result v$allowed
            """)
        }
        // Media3's own advice for falling behind the live window: go to the default position and prepare again.
        val (listener, player) = playerListener()
        val onError = mutableClassDefBy(listener).methods.singleOrNull {
            it.name == "onPlayerErrorChanged" && it.parameterTypes.map(Any::toString) == listOf(PLAYBACK_EXCEPTION)
        } ?: throw PatchException("Kick: the player's listener has no onPlayerErrorChanged")
        onError.apply {
            requireLocals(1)
            val self = thisRegister()
            val error = argumentRegister(0, PLAYBACK_EXCEPTION)
            requireLowRegisters("Kick's onPlayerErrorChanged listener", self, error)
            addInstructionsWithLabels(0, """
                iget-object v0, v$self, $player
                ${invokeStatic("$KICK_RECONNECT->onError(Ljava/lang/Object;Ljava/lang/Object;)Z", 0, error)}
                move-result v0
                if-eqz v0, :kick
                return-void
            """, ExternalLabel("kick", getInstruction(0)))
        }
        if (classDefBy(PLAYBACK_EXCEPTION).fields.none { it.name == "errorCode" && it.type == "I" }) {
            throw PatchException("Kick: Media3's PlaybackException has no errorCode")
        }
        bridge(KICK_RECONNECT, "behindLive", """
            check-cast p0, $PLAYBACK_EXCEPTION
            iget p0, p0, $PLAYBACK_EXCEPTION->errorCode:I
            const/16 v0, $ERROR_CODE_BEHIND_LIVE_WINDOW
            if-ne p0, v0, :other
            const/4 p0, 0x1
            return p0
            :other
            const/4 p0, 0x0
            return p0
        """, locals = 1)
        bridge(KICK_RECONNECT, "toLiveEdge", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
            move-result-object p0
            invoke-interface { p0 }, $MEDIA3_PLAYER->seekToDefaultPosition()V
            invoke-interface { p0 }, $MEDIA3_PLAYER->prepare()V
            return-void
        """)
        kickSettings.add(
            SwitchSetting(
                "reconnect_after_outage",
                "Reconnect after an outage",
                "Waits up to five minutes for the network to return, then plays on. Kick gives up after about ten " +
                    "seconds.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
