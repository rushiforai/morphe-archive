package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.audioInterruptionsSetting
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.requireLocals
import io.github.jordanwoodson.patches.shared.thisRegister
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.twitch.shared.replaceInstruction
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val AUDIO_FOCUS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchAudioFocus;"
private const val MANAGER = "Landroid/media/AudioManager;"
private const val LISTENER = "Landroid/media/AudioManager\$OnAudioFocusChangeListener;"

@Suppress("unused")
val audioInterruptionsPatch = bytecodePatch(
    name = "Audio interruptions",
    description = "Sets when other apps can pause playback. Phone calls still pause it.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // The native players share one focus holder, which makes its listener in its constructor. The React Native
        // player's listener keeps its name. Both pause on any loss.
        val holder = NativeAudioFocusFingerprint.twitchMatch("native audio focus").originalMethod
        val nativeListener = holder.implementation!!.instructions
            .filter { it.opcode == Opcode.NEW_INSTANCE }
            .map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .mapNotNull { type -> classDefByOrNull(type)?.takeIf { LISTENER in it.interfaces } }
            .singleOrNull() ?: throw PatchException("Twitch: the native audio focus listener changed")
        listOf(
            mutableClassDefBy(nativeListener).methods.single {
                it.name == "onAudioFocusChange" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
            },
            ReactAudioFocusFingerprint.twitchMatch("React Native audio focus").method,
        ).forEach { method ->
            method.requireLocals(1)
            method.addInstructionsWithLabels(
                0,
                """
                    ${invokeStatic("$AUDIO_FOCUS->ignores(${LISTENER}I)Z", method.thisRegister(), method.argumentRegister(0, "I"))}
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", method.getInstruction(0)),
            )
        }
        Locators.record("twitch.audio_focus.native_listener", nativeListener.type)

        // Every request for the focus, so the extension can tell a loss to another of Twitch's own players.
        val users = mutableSetOf<String>()
        AudioFocusRequestFingerprint.matchAll().forEach { match ->
            val method = match.method
            // Not the extension's own calls, which are what the others become.
            if (method.definingClass.startsWith("Lio/github/jordanwoodson/")) return@forEach
            method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return@forEachIndexed
                if (call.definingClass != MANAGER || call.name != "requestAudioFocus") return@forEachIndexed
                val registers = (instruction as? FiveRegisterInstruction)
                    ?.run { listOf(registerC, registerD, registerE, registerF).take(registerCount) }
                    ?: throw PatchException("Twitch: ${method.definingClass} asks for the audio focus differently")
                method.replaceInstruction(index, invokeStatic(
                    "$AUDIO_FOCUS->request($MANAGER${call.parameterTypes.joinToString("")})I", *registers.toIntArray()))
                users += method.definingClass
            }
        }
        if (holder.definingClass !in users || users.none { it.startsWith("Lcom/twitchrn/player/") }) {
            throw PatchException("Twitch: a player no longer asks for the audio focus itself: $users")
        }

        twitchSettings.add(audioInterruptionsSetting("Twitch"))
    }
}
