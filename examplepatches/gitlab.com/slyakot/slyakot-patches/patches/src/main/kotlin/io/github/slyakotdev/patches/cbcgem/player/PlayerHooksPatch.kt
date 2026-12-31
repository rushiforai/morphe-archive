package io.github.slyakotdev.patches.cbcgem.player

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import io.github.slyakotdev.patches.cbcgem.shared.EXTENSION
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.classFrom
import io.github.slyakotdev.patches.cbcgem.shared.fieldUses
import io.github.slyakotdev.patches.cbcgem.shared.fillStub
import io.github.slyakotdev.patches.cbcgem.shared.hasLiteral
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.isFrom
import io.github.slyakotdev.patches.cbcgem.shared.isStatic
import io.github.slyakotdev.patches.cbcgem.shared.isTvApp
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.methodOf
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.takes
import io.github.slyakotdev.patches.cbcgem.shared.typeFrom
import io.github.slyakotdev.patches.cbcgem.shared.usesFieldOf

internal const val PLAYER_HOOKS = "${EXTENSION}PlayerHooks;"
internal const val VIDEO_ACTIVITY = "Ltv/tou/android/video/VideoFullscreenActivity;"
private const val VIDEO_ACTIVITY_TV = "Ltv/tou/android/video/VideoActivityTv;"
internal const val PLAYER_CONTROLLER = "PlayerController.kt"
private const val PLAYER_STATE = "Lcom/radiocanada/fx/player/controller/models/PlayerControllerState;"

/**
 * What the playback speed and picture-in-picture patches share: the ExoPlayer instance, the player
 * screen, state changes and the mode of the Compose controls.
 */
internal val playerHooksPatch = patch(description = "Shared CBC Gem player hooks.") {
    dependsOn(appCodePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val player = typeFrom("Player.java")

        // The constructor builds the ExoPlayer and stores it in a field.
        methodFrom(PLAYER_CONTROLLER, "the player controller") {
            name == "<init>" && fieldUses.any { it.type == player }
        }.apply {
            val stored = indexOf("the stored player") { opcode == Opcode.IPUT_OBJECT && usesFieldOf(player) }
            val register = getInstruction<TwoRegisterInstruction>(stored).registerA
            addInstructions(
                stored + 1,
                "invoke-static/range {v$register .. v$register}, $PLAYER_HOOKS->onPlayerCreated(Ljava/lang/Object;)V",
            )
        }

        // Runs on the main thread for every state change, before listeners hear of it.
        methodFrom(PLAYER_CONTROLLER, "the player state change") {
            isStatic && returnType == "V" && args == listOf(definingClass, PLAYER_STATE) &&
                calls.any { it.name == "notifyPlayerStateChanged" }
        }.prepend("invoke-static {}, $PLAYER_HOOKS->onPlayerState()V")

        // Which controls to draw in the given mode.
        methodFrom("ControlsVisibility.kt", "the player controls visibility") {
            isStatic && args.firstOrNull()?.isFrom("ControlsMode.kt") == true
        }.apply {
            prepend(
                """
                    invoke-static {p0}, $PLAYER_HOOKS->onControlsMode(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p0
                    check-cast p0, ${args.first()}
                """,
            )
        }

        methodOf(if (isTvApp) VIDEO_ACTIVITY_TV else VIDEO_ACTIVITY, "the player screen") { name == "onCreate" }.apply {
            addInstructions(
                indexOf("the end of onCreate") { opcode == Opcode.RETURN_VOID },
                "invoke-static {p0}, $PLAYER_HOOKS->onActivityCreated(Landroid/app/Activity;)V",
            )
        }

        // The media3 `Player` methods are found through what `BasePlayer` does with them.
        val basePlayer = typeFrom("BasePlayer.java")
        val window = classFrom("Timeline.java", "the media3 timeline window") {
            // Period has no public object fields besides ids; only Window holds a MediaItem.
            instanceFields.any { it.type.isFrom("MediaItem.java") }
        }.type
        // play() is setPlayWhenReady(true).
        val setPlayWhenReady = classDefBy(basePlayer).methods
            .flatMap { it.calls }.filter { it.returnType == "V" && it.takes("Z") }.map { it.name }.toSet().single()
        // playbackState == STATE_READY && playWhenReady && no suppression.
        val isPlaying = methodOf(basePlayer, "isPlaying") {
            returnType == "Z" && args.isEmpty() && hasLiteral(3) && calls.count() == 3
        }.name
        // window.isLive(), the only method of the window that is asked.
        val isLive = methodOf(basePlayer, "isCurrentMediaItemLive") {
            returnType == "Z" && calls.any { it.definingClass == window && it.returnType == "Z" }
        }.name
        val parametersType = typeFrom("PlaybackParameters.java")
        val setParameters = methodOf(player, "setPlaybackParameters") {
            returnType == "V" && args == listOf(parametersType)
        }.name

        for ((stub, method) in mapOf("isPlaying" to isPlaying, "isLive" to isLive)) {
            fillStub(
                "PlayerHooks", stub,
                """
                    check-cast p0, $player
                    invoke-interface {p0}, $player->$method()Z
                    move-result p0
                    return p0
                """,
            )
        }
        fillStub(
            "PlayerHooks", "setPlayWhenReady",
            """
                check-cast p0, $player
                invoke-interface {p0, p1}, $player->$setPlayWhenReady(Z)V
                return-void
            """,
        )
        fillStub(
            "PlayerHooks", "setSpeed",
            """
                check-cast p0, $player
                new-instance t0, $parametersType
                invoke-direct {t0, p1}, $parametersType-><init>(F)V
                invoke-interface {p0, t0}, $player->$setParameters($parametersType)V
                return-void
            """,
        )
    }
}
