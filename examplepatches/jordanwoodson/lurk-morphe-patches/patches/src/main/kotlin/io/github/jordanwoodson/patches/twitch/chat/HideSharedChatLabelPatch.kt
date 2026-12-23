package io.github.jordanwoodson.patches.twitch.chat

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.shared.settings.isEnabled
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructionsWithLabels
import io.github.jordanwoodson.patches.twitch.shared.requireFreeRegister
import io.github.jordanwoodson.patches.twitch.shared.twitchHermes
import io.github.jordanwoodson.patches.twitch.shared.twitchHermesPatch
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

@Suppress("unused")
val hideSharedChatLabelPatch = bytecodePatch(
    name = "Hide shared chat label",
    description = "Hides the button under the player that says which channels share the chat.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, twitchHermesPatch)
    execute {
        // Native: one function makes the state of the row under the player: guests ("Live with"), a shared chat
        // ("Sharing Chat with") or both, all as a CollaborationPill, or nothing. The last two become nothing.
        val pill = CollaborationPillFingerprint.twitchMatch("collaboration label").classDef
        val match = SharedChatLabelFingerprint.twitchMatch("shared chat label")
        val method = match.method
        val code = method.implementation!!.instructions.toList()
        val hidden = code.filter { it.opcode == Opcode.SGET_OBJECT }
            .map { (it as ReferenceInstruction).reference as FieldReference }
            .filter { it.type == it.definingClass && classDefBy(it.type).superclass == pill.superclass }
            .distinctBy { it.toString() }.singleOrNull() ?: throw PatchException("Twitch: no single empty collaboration state")
        // After each label's string: the call that makes the state, and its result.
        listOf(1, 0).forEach { label ->
            val from = match.instructionMatches[label].index
            val made = (from..from + 12).firstOrNull {
                ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.returnType == pill.type
            } ?: throw PatchException("Twitch: the shared chat label's state changed")
            val result = code[made + 1]
            if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Twitch: the shared chat label's state is unused")
            val state = (result as OneRegisterInstruction).registerA
            // The guests' row jumps to the instruction after one of these, past what is inserted: it keeps its label.
            method.requireFreeRegister(made + 2, 0, "shared chat label")
            if (state == 0) throw PatchException("Twitch: the shared chat label's register changed")
            method.addInstructionsWithLabels(made + 2, isEnabled(HIDE_SHARED_CHAT_LABEL, "v0") + """
                if-eqz v0, :lurk_keep_label
                sget-object v$state, $hidden
            """, ExternalLabel("lurk_keep_label", method.getInstruction(made + 2)))
        }
        twitchHermes.hideSharedChatLabel()

        twitchSettings.add(SwitchSetting(HIDE_SHARED_CHAT_LABEL, "Hide shared chat label",
            "Remove \"Sharing Chat with\" and \"Live and Sharing Chat with\" under the player. \"Live with\" stays, " +
                "and so do the messages from the other channels.",
            Section.INTERFACE, default = false, restart = true))
    }
}
