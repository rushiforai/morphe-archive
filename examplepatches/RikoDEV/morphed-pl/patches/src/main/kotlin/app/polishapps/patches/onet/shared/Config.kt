package app.polishapps.patches.onet.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.polishapps.patches.poczta.shared.methodsIn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** The app's remote and bundled configuration is parsed into data classes with unobfuscated names. */
internal const val CONFIG_PACKAGE = "Lpl/rasp/premium/onet/services/techconfig/model/"

/**
 * Makes every constructor of [type] store [constant] (a `const` instruction without its register) in the
 * first declared field, whatever the configuration says. The instruction replaces the store in place, so
 * branches that targeted the store run it too.
 */
internal fun BytecodePatchContext.pinFirstField(type: String, constant: (Int) -> String) {
    val field = classDefByOrNull(type)?.fields?.firstOrNull { it.name == "a" }
        ?: throw PatchException("$type: field a not found")
    var pinned = 0
    methodsIn(type) { it.name == "<init>" }.forEach { constructor ->
        val stores = constructor.instructions.withIndex().filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            reference?.definingClass == type && reference.name == field.name &&
                (instruction.opcode == Opcode.IPUT_BOOLEAN || instruction.opcode == Opcode.IPUT_OBJECT)
        }.map { (index, instruction) -> Triple(index, instruction.opcode, instruction as TwoRegisterInstruction) }

        stores.asReversed().forEach { (index, opcode, store) ->
            val value = store.registerA
            val name = if (opcode == Opcode.IPUT_BOOLEAN) "iput-boolean" else "iput-object"
            constructor.replaceInstruction(index, constant(value))
            constructor.addInstructions(index + 1, "$name v$value, v${store.registerB}, $type->${field.name}:${field.type}")
            pinned++
        }
    }
    if (pinned == 0) throw PatchException("$type: no constructor stores ${field.name}")
}
