package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KICK_SPEED = "Lio/github/jordanwoodson/extension/shared/kick/KickSpeed;"

/**
 * Fills KickSpeed's bridges to Kick's player: whether it plays, whether what it plays is live, and its speed, set
 * through the player's own setter so that Kick's speed menu follows.
 */
internal val kickSpeedPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        bridge(KICK_SPEED, "videoPlayer", """
            check-cast p0, $PLAYER_VIEW
            invoke-virtual { p0 }, $PLAYER_VIEW->getVideoPlayer()$VIDEO_PLAYER
            move-result-object p0
            return-object p0
        """)
        for ((name, question) in listOf("live" to "isCurrentMediaItemLive", "playing" to "isPlaying")) {
            bridge(KICK_SPEED, name, """
                check-cast p0, $VIDEO_PLAYER
                invoke-virtual { p0 }, $VIDEO_PLAYER->getPlayer()$EXO_PLAYER
                move-result-object p0
                invoke-interface { p0 }, $MEDIA3_PLAYER->$question()Z
                move-result p0
                return p0
            """)
        }
        bridge(KICK_SPEED, "id", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getPlayerId()Ljava/lang/String;
            move-result-object p0
            return-object p0
        """)
        bridge(KICK_SPEED, "speed", """
            check-cast p0, $VIDEO_PLAYER
            invoke-virtual { p0 }, $VIDEO_PLAYER->getPlaybackParameters()$PLAYBACK_PARAMETERS
            move-result-object p0
            iget p0, p0, $PLAYBACK_PARAMETERS->speed:F
            return p0
        """)
        bridge(KICK_SPEED, "setSpeed", """
            check-cast p0, $VIDEO_PLAYER
            new-instance v0, $PLAYBACK_PARAMETERS
            invoke-direct { v0, p1 }, $PLAYBACK_PARAMETERS-><init>(F)V
            invoke-virtual { p0, v0 }, $VIDEO_PLAYER->setPlaybackParameters($PLAYBACK_PARAMETERS)V
            return-void
        """, locals = 1)
    }
}

/** Tells KickSpeed when a source loads, when it is ready to play, and which speed is picked in Kick's menu. */
private val startSpeedPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSpeedPatch)

    execute {
        PlayerPrepareFingerprint.kickMatch("player prepare").method.apply {
            addInstructions(0, invokeStatic("$KICK_SPEED->onLoad(Ljava/lang/Object;)V", parameterRegister(0)))
        }
        onPlaybackState("$KICK_SPEED->onPlaybackState(Ljava/lang/Object;I)V")

        // new PlaybackParameters(speed, pitch), then player.setPlaybackParameters(it): the pick is handed over just
        // before the call, while the registers of both still hold the speed and the player.
        SetPlaybackRateFingerprint.kickMatch("player playbackRate setter").method.apply {
            val code = implementation!!.instructions.toList()
            fun call(opcode: Opcode, owner: String, name: String) = code.withIndex().singleOrNull { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                instruction.opcode == opcode && reference?.definingClass == owner && reference.name == name
            } ?: throw PatchException("Kick: the player's playbackRate setter no longer calls $name once")
            val (made, make) = call(Opcode.INVOKE_DIRECT, PLAYBACK_PARAMETERS, "<init>")
            val (set, setter) = call(Opcode.INVOKE_VIRTUAL, VIDEO_PLAYER, "setPlaybackParameters")
            make as FiveRegisterInstruction
            setter as FiveRegisterInstruction
            if (set != made + 1 || make.registerCount != 3 || setter.registerD != make.registerC) {
                throw PatchException("Kick: the player's playbackRate setter changed")
            }
            addInstructions(set, invokeStatic("$KICK_SPEED->onPicked(Ljava/lang/Object;F)V", setter.registerC, make.registerD))
        }
    }
}

@Suppress("unused")
val defaultPlaybackSpeedPatch = bytecodePatch(
    name = "Default playback speed",
    description = "Sets the speed videos start at until you choose another in the player.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(startSpeedPatch)

    execute {
        // Values are the speed in hundredths, as in the Rumble patch of the same name.
        kickSettings.add(
            ChoiceSetting(
                "default_speed",
                "Default playback speed",
                "The speed videos start at until you pick one in the player. Remember playback speed, when on, " +
                    "keeps your pick instead.",
                Section.PLAYBACK,
                default = "0",
                choices = listOf(
                    "1x (Kick's)" to "0", "0.5x" to "50", "0.75x" to "75", "0.9x" to "90", "1.25x" to "125",
                    "1.5x" to "150", "1.75x" to "175", "2x" to "200",
                ),
            ),
        )
    }
}

@Suppress("unused")
val rememberPlaybackSpeedPatch = bytecodePatch(
    name = "Remember playback speed",
    description = "Keeps your last playback speed across videos and app restarts.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(startSpeedPatch)

    execute {
        kickSettings.add(
            SwitchSetting(
                "remember_speed",
                "Remember playback speed",
                "Keep the speed you last picked for every video, also after a restart. Live streams stay at 1x.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
