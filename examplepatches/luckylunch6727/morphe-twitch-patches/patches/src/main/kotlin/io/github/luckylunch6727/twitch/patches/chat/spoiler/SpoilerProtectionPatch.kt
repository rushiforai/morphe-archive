package io.github.luckylunch6727.twitch.patches.chat.spoiler

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.luckylunch6727.twitch.patches.misc.settings.settingsPatch
import io.github.luckylunch6727.twitch.patches.shared.Constants.COMPATIBILITY_TWITCH
import io.github.luckylunch6727.twitch.patches.shared.Constants.LATENCY_GUARD_CLASS
import io.github.luckylunch6727.twitch.patches.shared.enableFeature
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch
import io.github.luckylunch6727.twitch.patches.theatre.theatreFragmentHookPatch
import io.github.luckylunch6727.twitch.patches.theatre.theatreRenderHookPatch

/**
 * The work is done by the extension. This patch gives it every video player the app creates,
 * so it can read how far behind live the video is and change the playback speed.
 * The theatre hooks tell when a live stream is open and give the player view for the badge.
 */
@Suppress("unused")
val spoilerProtectionPatch = bytecodePatch(
    name = "Spoiler protection",
    description = "Keeps live video close to chat so chat does not spoil what is about to happen: " +
        "plays a little faster while the video is behind, can show how far behind it is, " +
        "and can stop danmaku while it is far behind. Chat is never delayed. " +
        "Can be configured in the app settings menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(sharedExtensionPatch, settingsPatch, theatreRenderHookPatch, theatreFragmentHookPatch)

    execute {
        enableFeature("spoilerProtection")

        MediaPlayerBuildFingerprint.method.apply {
            val returnIndices = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
            if (returnIndices.isEmpty()) throw PatchException("No return in MediaPlayer.Builder.build")

            returnIndices.asReversed().forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                // Replaced, not inserted before, so branches to the return also reach the hook.
                replaceInstruction(
                    index,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$LATENCY_GUARD_CLASS->onPlayerCreated(Ljava/lang/Object;)V",
                )
                addInstructions(index + 1, "return-object v$register")
            }
        }
    }
}
