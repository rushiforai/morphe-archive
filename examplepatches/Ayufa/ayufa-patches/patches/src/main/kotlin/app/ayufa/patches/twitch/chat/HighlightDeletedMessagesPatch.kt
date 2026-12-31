package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_SETTINGS
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val highlightDeletedMessagesPatch = bytecodePatch(
    name = "Highlight deleted messages",
    description = "Adds a subtle red background highlight to moderated chat messages shown by the Show deleted messages patch.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, showDeletedMessagesPatch)

    execute {
        // TwitchSettings.isHighlightDeletedMessagesEnabled() is gated by highlightDeletedMessagesPatched();
        // flip the stub from false to true so highlighting is only active when this patch is applied.
        val method = mutableClassDefBy(TWITCH_SETTINGS).methods.singleOrNull {
            it.name == "highlightDeletedMessagesPatched" &&
                it.parameterTypes.isEmpty() &&
                it.returnType == "Z"
        } ?: throw PatchException("Twitch: missing TwitchSettings.highlightDeletedMessagesPatched stub")
        val implementation = method.implementation
        val first = implementation?.instructions?.firstOrNull()
        if (implementation == null || first?.opcode != Opcode.CONST_4) {
            throw PatchException("Twitch: unexpected highlight deleted messages stub")
        }
        val register = (first as OneRegisterInstruction).registerA
        method.replaceInstruction(0, BuilderInstruction11n(Opcode.CONST_4, register, 1))
    }
}
