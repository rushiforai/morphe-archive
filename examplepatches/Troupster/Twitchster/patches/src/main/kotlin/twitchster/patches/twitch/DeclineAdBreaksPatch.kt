package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import twitchster.patches.twitch.Constants.ADS
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

private const val NO_AD_CONTEXT = "No ad context"

private fun Method.handlesAdContext() = implementation?.instructions?.any {
    it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == NO_AD_CONTEXT
} == true

/**
 * At an ad break Twitch's app asks Twitch for an ad context (the GraphQL query GrandDads) and then
 * checks the answer: if it is the "no ad context" object it logs "No ad context" and skips the
 * ad, otherwise it goes on to request the ad. The check compares the answer with that object
 * (sget-object of a singleton, then Object.equals). Before the check, while the setting is on,
 * the answer is replaced with that object, as PurpleTV's ad blocker answers the same question.
 */
@Suppress("unused")
val declineAdBreaksPatch = patch(
    name = "Decline ad breaks",
    description = "When a stream wants an ad break, the app treats it as having no ad to show, " +
        "as PurpleTV's ad blocker does.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch, recordStreamRequestPatch)

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.handlesAdContext() }) owners += classDef.type
        }
        var hooked = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.handlesAdContext() }.forEach { method ->
                val code = method.implementation!!.instructions.toList()
                val text = code.indexOfFirst {
                    it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as StringReference).string == NO_AD_CONTEXT
                }
                // The comparison just before the log line.
                val check = (text - 1 downTo maxOf(0, text - 8)).firstOrNull { at ->
                    val get = code[at]
                    if (get.opcode != Opcode.SGET_OBJECT) return@firstOrNull false
                    val field = (get as ReferenceInstruction).reference as FieldReference
                    val equals = code.getOrNull(at + 1) ?: return@firstOrNull false
                    field.type == field.definingClass && equals.opcode == Opcode.INVOKE_VIRTUAL &&
                        ((equals as ReferenceInstruction).reference as MethodReference).name == "equals"
                } ?: return@forEach
                val get = code[check]
                val field = (get as ReferenceInstruction).reference as FieldReference
                val singleton = (get as OneRegisterInstruction).registerA
                val equals = code[check + 1] as Instruction35c
                val answer = equals.registerC
                if (equals.registerD != singleton || answer == singleton) return@forEach
                method.addInstructionsWithLabels(
                    check,
                    """
                        invoke-static {}, $ADS->declineAdContext()Z
                        move-result v$singleton
                        if-eqz v$singleton, :twitchster_check
                        sget-object v$answer, ${field.definingClass}->${field.name}:${field.type}
                    """,
                    ExternalLabel("twitchster_check", method.getInstruction(check)),
                )
                hooked++
            }
        }
        if (hooked == 0) throw PatchException("The ad break check is no longer found (${owners.size} candidates)")
        enableFeature("enableDeclineAds")
    }
}
