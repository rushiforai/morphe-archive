package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_FEATURES
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPANNABLE_BUILDER = "Landroid/text/SpannableStringBuilder;"
private const val CENSORED_TEXT_TOKEN = "Lr8p;"

internal object CensoredMessageFormatterFingerprint : Fingerprint(
    name = "a",
    returnType = "Landroid/text/SpannedString;",
    strings = listOf("https://images-na.curseapp.net/", "is_gif_animations_enabled"),
)

@Suppress("unused")
val revealCensoredMessagesPatch = bytecodePatch(
    name = "Reveal censored messages",
    description = "Shows the original text of chat messages masked by Twitch's chat filters instead of asterisks.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val method = CensoredMessageFormatterFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // Locate the CensoredTextToken branch: iget-object vText, vToken, Lr8p;->a
        val maskedFieldIndex = instructions.indices.singleOrNull { index ->
            val inst = instructions[index]
            val field = (inst as? ReferenceInstruction)?.reference as? FieldReference
            inst.opcode == Opcode.IGET_OBJECT &&
                field?.definingClass == CENSORED_TEXT_TOKEN &&
                field.name == "a" &&
                field.type == "Ljava/lang/String;"
        } ?: throw PatchException("Twitch: censored message text field not found")
        val maskedField = instructions[maskedFieldIndex]
        val textReg = (maskedField as OneRegisterInstruction).registerA

        val scratchInst = instructions.getOrNull(maskedFieldIndex + 1)
        if (scratchInst?.opcode != Opcode.NEW_INSTANCE) {
            throw PatchException("Twitch: unexpected censored message mask block")
        }
        val scratchReg = (scratchInst as OneRegisterInstruction).registerA

        // Find the append(spannableString) that adds the masked '*' text to the line builder.
        val appendIndex = (maskedFieldIndex + 1 until instructions.size).firstOrNull { index ->
            val inst = instructions[index]
            val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
            inst.opcode == Opcode.INVOKE_VIRTUAL &&
                ref?.definingClass == SPANNABLE_BUILDER &&
                ref.name == "append" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/CharSequence;") &&
                ref.returnType == SPANNABLE_BUILDER
        } ?: throw PatchException("Twitch: censored message append call not found")
        val builderReg = (instructions[appendIndex] as FiveRegisterInstruction).registerC

        // The original branch ends with a goto back to the token loop head. Reuse that target
        // for the fast path so the real text is appended without any ClickableSpan/confirmation UI.
        val gotoIndex = (appendIndex + 1 until instructions.size).firstOrNull {
            instructions[it].opcode == Opcode.GOTO
        } ?: throw PatchException("Twitch: censored message loop jump not found")
        val goto = instructions[gotoIndex] as OffsetInstruction
        var gotoUnit = 0
        for (i in 0 until gotoIndex) gotoUnit += instructions[i].codeUnits
        val destUnit = gotoUnit + goto.codeOffset
        var unit = 0
        val loopHead = instructions.firstOrNull { ins ->
            val hit = unit == destUnit
            unit += ins.codeUnits
            hit
        } ?: throw PatchException("Twitch: could not resolve censored message loop target")

        if (textReg > 15 || builderReg > 15 || scratchReg > 15) {
            throw PatchException("Twitch: unexpected censored message registers")
        }

        method.addInstructionsWithLabels(
            maskedFieldIndex + 1,
            """
                invoke-static {}, $TWITCH_FEATURES->revealCensoredMessages()Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :ayufa_keep_censored
                invoke-virtual { v$builderReg, v$textReg }, $SPANNABLE_BUILDER->append(Ljava/lang/CharSequence;)$SPANNABLE_BUILDER
                goto :ayufa_censored_done
            """,
            ExternalLabel("ayufa_keep_censored", instructions[maskedFieldIndex + 1]),
            ExternalLabel("ayufa_censored_done", loopHead),
        )
    }
}
