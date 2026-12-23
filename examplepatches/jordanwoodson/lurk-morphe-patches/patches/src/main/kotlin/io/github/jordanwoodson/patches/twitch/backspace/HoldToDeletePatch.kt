package io.github.jordanwoodson.patches.twitch.backspace

import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.chat.instructionList
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.replaceInstruction
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val BACKSPACE_CLASS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchEmoteBackspace;"
private const val KEY = "emotes_picker_hold_delete"
private const val WHOLE_KEY = "emotes_picker_delete_whole"
private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val holdToDeletePatch = bytecodePatch(
    name = "Hold backspace",
    description = "Hold backspace in the emote picker to keep deleting characters, or delete a whole emote with one tap.",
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

        twitchSettings.add(SwitchSetting(KEY, "Hold backspace",
            "Holding the emote picker's backspace button keeps deleting until you let go.",
            Section.CHAT, default = false))
        hookWholeEmotes()
        twitchSettings.add(SwitchSetting(WHOLE_KEY, "Delete whole emotes",
            "A tap on the emote picker's backspace button deletes the whole emote before the cursor.",
            Section.CHAT, default = false))
    }
}

/** The picker's delete reaches a message field through the extension, which knows the emotes the picker listed. */
private fun BytecodePatchContext.hookWholeEmotes() {
    val sites = EmotePickerDeleteFingerprint.matchAll()
    if (sites.size != 2) throw PatchException("Twitch: the emote picker deletes in ${sites.size} message fields, not in chat and whispers")
    sites.forEachIndexed { site, match ->
        val call = match.instructionMatches.last()
        val registers = call.instruction as? FiveRegisterInstruction
            ?: throw PatchException("Twitch: unexpected emote picker delete")
        recordSite(site, match)
        match.method.replaceInstruction(call.index, invokeStatic(
            "$BACKSPACE_CLASS->delete(Landroid/view/View;Landroid/view/KeyEvent;)Z", registers.registerC, registers.registerD))
    }

    val entry = EmoteMessageInputFingerprint.twitchMatch("emote picker entry").classDef
    val constructor = entry.methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(STRING, STRING, "Z")
    } ?: throw PatchException("Twitch: the emote picker's entry has no (code, ID, recent) constructor")
    Locators.record("twitch.emote_backspace.entry", constructor)
    constructor.addInstructions(0, invokeStatic("$BACKSPACE_CLASS->listed($STRING)V", constructor.argumentRegister(0)))
}

/**
 * For the probe, which runs Twitch's own code: the class with the delete, the fields it walks to the message field
 * and the type of the event it answers to. Only recorded, so an unexpected shape leaves them out.
 */
private fun recordSite(site: Int, match: Match) {
    val code = match.method.instructionList()
    val at = match.instructionMatches.first().index
    val fields = mutableListOf<String>()
    var index = at - 1
    while (index >= 0 && fields.size < 4) {
        val reference = (code[index] as? ReferenceInstruction)?.reference
        if (code[index].opcode == Opcode.IGET_OBJECT && reference != null) fields.add(0, reference.toString())
        index--
    }
    val event = (index downTo 0).firstOrNull { code[it].opcode == Opcode.INSTANCE_OF || code[it].opcode == Opcode.SGET_OBJECT }
        ?.let { (code[it] as ReferenceInstruction).reference }
    val type = (event as? TypeReference)?.type ?: (event as? FieldReference)?.type ?: return
    Locators.record("twitch.emote_backspace.site_$site", (listOf(match.classDef.type, type) + fields).joinToString(" "))
}
