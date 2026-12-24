package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val BADGES = "Lapp/tweakbox/extension/reddit/ActivityBadges;"
private const val LIST = "Ljava/util/List;"

/**
 * Lets Reddit's own card headers mark recovered posts. Each header model's constructor receives the post id and the
 * list of action indicators Reddit draws beside the timestamp (pinned, locked, removed); the extension adds Reddit's
 * archived or removed indicator for posts it recovered, and Reddit draws the icon itself, in its own place and style.
 * Reddit has two such headers (feed cards and post previews); both are hooked.
 */
internal fun installRecoveryIndicators() {
    val mappers = MetadataCellMapperFingerprint.matchAll()
    check(mappers.isNotEmpty()) { "No card header mapper found" }
    mappers.map { it.originalMethod.returnType }.distinct().forEach { model ->
        val constructors = Fingerprint(
            definingClass = model,
            name = "<init>",
            filters = listOf(fieldAccess(definingClass = model, opcode = Opcode.IPUT_OBJECT, type = LIST)),
        ).matchAll()
        val primary = constructors.single { indicatorList(it.originalMethod.parameterTypes.map { type -> type.toString() }) > 0 }
        check(hook(primary.method)) { "No header constructor stores its indicators in $model" }
    }
}

/** The parameter index of the action indicators (the second of the only two adjacent lists), or -1. */
private fun indicatorList(types: List<String>): Int {
    if (types.firstOrNull() != "Ljava/lang/String;") return -1
    val pairs = types.windowed(2).withIndex().filter { it.value == listOf(LIST, LIST) }
    return if (pairs.size == 1) pairs.single().index + 1 else -1
}

private fun hook(constructor: MutableMethod): Boolean {
    val types = constructor.parameterTypes.map { it.toString() }
    val actions = indicatorList(types)
    val implementation = constructor.body
    // Parameters sit in the last registers; p0 is this and wide parameters take two.
    val firstParameter = implementation.registerCount - (1 + types.sumOf { if (it == "J" || it == "D") 2 else 1 })
    fun register(index: Int) = firstParameter + 1 + types.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }
    // What each register holds: a parameter's index, as it was on entry or after a move.
    val parameterOf = HashMap<Int, Int>()
    for (index in types.indices) parameterOf[register(index)] = index
    val fieldOf = HashMap<Int, FieldReference>()
    for (instruction in constructor.instructions) {
        when (instruction.opcode) {
            Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16 -> {
                val move = instruction as TwoRegisterInstruction
                val source = parameterOf[move.registerB]
                if (source != null) parameterOf[move.registerA] = source else parameterOf.remove(move.registerA)
            }
            Opcode.IPUT_OBJECT -> {
                val put = instruction as TwoRegisterInstruction
                if (put.registerB != firstParameter) continue
                val source = parameterOf[put.registerA]
                if (source != null && source !in fieldOf) fieldOf[source] = (instruction as ReferenceInstruction).reference as FieldReference
            }
            else -> if (instruction.opcode.setsRegister() && instruction is OneRegisterInstruction) {
                parameterOf.remove(instruction.registerA)
                if (instruction.opcode.setsWideRegister()) parameterOf.remove(instruction.registerA + 1)
            }
        }
    }
    val link = fieldOf[0] ?: return false
    val list = fieldOf[actions] ?: return false
    // At each return the parameters are spent: p1 and p2 are free to reuse.
    constructor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        .sortedDescending().forEach { index ->
            constructor.addInstructions(
                index,
                """
                    iget-object p1, p0, $link
                    iget-object p2, p0, $list
                    invoke-static {p1, p2}, $BADGES->indicators(Ljava/lang/String;Ljava/util/List;)V
                """.trimIndent(),
            )
        }
    return true
}
