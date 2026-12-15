package app.venus.patches

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * R8 merges small classes of one shape (Kotlin lambdas, OkHttp interceptors, lifecycle listeners) into a single
 * class. Each instance keeps which original it is in an int field, and every method starts by switching on it.
 * A hook in such a method has to run only for its own case, and the case number changes with every build, so it
 * is picked here at patch time by what the case's code does.
 *
 * [discriminator] is the int field as a smali reference, [key] the case value, and [code] that case's
 * instructions, from its switch target up to the next one.
 */
internal class MergedCase(val discriminator: String, val key: Int, val code: List<Instruction>) {
    /**
     * Smali that copies `this` into [self] and jumps to [label] unless this instance is the case's. [self],
     * [scratch] and [key] are different locals below v16; locals hold nothing at method entry, so a guard at index 0
     * may overwrite any of them. Counts as [ONLY_SIZE] instructions.
     */
    fun only(self: String, scratch: String, key: String, label: String) = """
        move-object/from16 $self, p0
        iget $scratch, $self, $discriminator
        const $key, ${this.key}
        if-ne $scratch, $key, :$label
    """

    /**
     * The field this case reads and casts to [type] (a target-build descriptor), as a smali reference. R8 may copy the
     * value to another register between the read and the cast, so moves are followed back to the iget-object.
     */
    fun fieldCastTo(type: String): String {
        val moves = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
        for ((index, instruction) in code.withIndex()) {
            if (instruction.opcode != Opcode.CHECK_CAST) continue
            if (((instruction as ReferenceInstruction).reference).toString() != type) continue
            var register = (instruction as OneRegisterInstruction).registerA
            for (earlier in code.subList(0, index).asReversed()) {
                if (earlier !is OneRegisterInstruction || earlier.registerA != register) continue
                if (earlier.opcode == Opcode.IGET_OBJECT) return (earlier as ReferenceInstruction).reference.toString()
                if (earlier.opcode !in moves) break
                register = (earlier as TwoRegisterInstruction).registerB
            }
        }
        throw PatchException("Merged case $key reads no field it casts to $type")
    }

    companion object {
        /** Instructions [only] adds. */
        const val ONLY_SIZE = 4
    }
}

/** Every reference [method] makes (strings, methods, fields, types), in target-build smali form. */
internal fun references(method: Method): List<String> =
    method.implementation?.instructions?.mapNotNull { instruction ->
        when (val reference = (instruction as? ReferenceInstruction)?.reference) {
            is StringReference -> reference.string
            null -> null
            else -> reference.toString()
        }
    } ?: emptyList()

/**
 * The case of a merged [method] whose code satisfies [belongs], or null when the method is not merged (it has no
 * switch on one of its class's int fields). Exactly one case must match.
 */
internal fun mergedCase(method: Method, what: String, belongs: (List<Instruction>) -> Boolean): MergedCase? {
    val code = method.implementation?.instructions?.toList() ?: throw PatchException("$what has no code")
    val addresses = IntArray(code.size)
    var address = 0
    for ((index, instruction) in code.withIndex()) { addresses[index] = address; address += instruction.codeUnits }
    val indexAt = addresses.withIndex().associate { (index, at) -> at to index }
    for ((switchIndex, switch) in code.withIndex()) {
        if (switch.opcode != Opcode.PACKED_SWITCH && switch.opcode != Opcode.SPARSE_SWITCH) continue
        val selector = (switch as OneRegisterInstruction).registerA
        val read = code.subList(0, switchIndex).lastOrNull {
            (it as? OneRegisterInstruction)?.registerA == selector
        }
        val field = ((read as? ReferenceInstruction)?.reference as? FieldReference) ?: continue
        if (read.opcode != Opcode.IGET || field.definingClass != method.definingClass || field.type != "I") continue
        val payloadIndex = indexAt[addresses[switchIndex] + (switch as OffsetInstruction).codeOffset]
            ?: throw PatchException("$what: switch payload not found")
        val payload = code[payloadIndex] as SwitchPayload
        val targets = payload.switchElements.map { element ->
            element.key to (indexAt[addresses[switchIndex] + element.offset] ?: throw PatchException("$what: case target not found"))
        }
        val starts = (targets.map { it.second } + payloadIndex).toSortedSet()
        val cases = targets.map { (key, start) ->
            MergedCase("${field.definingClass}->${field.name}:I", key, code.subList(start, starts.first { it > start }))
        }.filter { belongs(it.code) }
        return cases.singleOrNull()
            ?: throw PatchException("$what: expected one merged case, found ${cases.map { it.key }}")
    }
    return null
}

/** True when [code] invokes a method whose smali reference is [reference]. */
internal fun List<Instruction>.invokes(reference: String) =
    any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == reference }

/** True when [code] has a const-string equal to [value]. */
internal fun List<Instruction>.hasString(value: String) =
    any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value }
