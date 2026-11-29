package io.github.jordanwoodson.patches.twitch.backspace

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.chat.instructionList
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val BACKSPACE_CLASS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchEmoteBackspace;"
private const val KEY = "emotes_picker_hold_delete"

@Suppress("unused")
val holdToDeletePatch = bytecodePatch(
    name = "Hold to delete in emote picker",
    description = "Adds a switch that makes the emote picker's backspace button keep deleting while it is held, as " +
        "a keyboard's does, instead of one character per tap. Starts off. Turn it on in Lurk settings > Chat.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        // `backspace = (ImageView) m(R.id.delete_emote_button)`: right after the cast the button goes to the
        // extension, which repeats the button's own click while it is held. Twitch sets its click listener later
        // in the same constructor.
        val method = EmotePickerBarFingerprint.twitchMatch("emote picker bar").method
        val instructions = method.instructionList()
        val id = resourceId(ResourceType.ID, "delete_emote_button")
        val lookup = instructions.indices.singleOrNull { (instructions[it] as? WideLiteralInstruction)?.wideLiteral == id }
            ?: throw PatchException("Twitch: unexpected emote picker bar")
        val cast = lookup + 3
        if (instructions.getOrNull(lookup + 2)?.opcode != Opcode.MOVE_RESULT_OBJECT ||
            instructions.getOrNull(cast)?.opcode != Opcode.CHECK_CAST ||
            ((instructions[cast] as ReferenceInstruction).reference as TypeReference).type != "Landroid/widget/ImageView;" ||
            (instructions[cast] as OneRegisterInstruction).registerA != (instructions[lookup + 2] as OneRegisterInstruction).registerA) {
            throw PatchException("Twitch: unexpected emote picker backspace lookup")
        }
        method.requireNotBranchTarget(cast + 1, "emote picker backspace")
        method.addInstructions(cast + 1, invokeStatic("$BACKSPACE_CLASS->attach(Landroid/view/View;)V",
            (instructions[cast] as OneRegisterInstruction).registerA))

        twitchSettings.add(SwitchSetting(KEY, "Hold to delete in the emote picker",
            "Holding the emote picker's backspace button keeps deleting until you let go.",
            Section.CHAT, default = false))
    }
}
