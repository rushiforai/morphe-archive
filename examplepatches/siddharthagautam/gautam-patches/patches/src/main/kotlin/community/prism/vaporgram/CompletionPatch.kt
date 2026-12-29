package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21t
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val skipToolCompletion = patch(
    name = "Skip creation tool completion interstitials",
    description = "Keep the existing completion actions for frame creation, sticker effects and background removal.",
    default = false
) {
    compatibleWith(vaporgram)
    execute {
        requireSupportedVersion()
        val loader = InterstitialRequest.matchAll(1..1).single().method
        val owners = listOf("StickerEffects", "RemoveImageBackground", "CreateFrame").map {
            "L${PACKAGE.replace('.', '/')}/ui/activities/creation/${it}Activity;"
        }
        fun manager(index: Int) = fieldAccess(opcode = Opcode.IGET_OBJECT,
            definingClass = owners[index], type = loader.definingClass)
        val completion = object : Fingerprint(
            isStatic = false,
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            filters = listOf(manager(0), string("effectImagePath"), manager(1), manager(2))
        ) {}
        val method = completion.matchAll(1..1).single().method
        val code = checkNotNull(method.implementation).instructions
        val calls = code.indices.filter { (code[it] as? ReferenceInstruction)?.reference == loader }
        check(calls.size == owners.size)
        val branches = calls.mapIndexed { index, call ->
            val read = (call - 5..call - 3).single { i ->
                val field = (code[i] as? Instruction22c)?.reference as? FieldReference
                code[i].opcode == Opcode.IGET_OBJECT && field?.definingClass == owners[index] &&
                    field.type == loader.definingClass
            }
            val test = read + 1
            val branch = code[test] as Instruction21t
            val target = call + 2
            check(branch.opcode == Opcode.IF_EQZ && code[call + 1].opcode == Opcode.GOTO)
            check(branch.registerA == (code[read] as Instruction22c).registerA &&
                branch.registerA == (code[call] as Instruction35c).registerC)
            check(branch.codeOffset == code.subList(test, target).sumOf { it.codeUnits })
            check(code[target].opcode == if (index == 0) Opcode.INVOKE_VIRTUAL else Opcode.IGET_OBJECT)
            test to code[target]
        }
        // Work backwards to preserve the indexes of earlier cases in the switch.
        for ((test, target) in branches.asReversed()) {
            method.addInstructions(test, "goto/16 :finishTool", ExternalLabel("finishTool", target))
        }
    }
}
