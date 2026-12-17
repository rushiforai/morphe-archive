package app.bin0culars.patches.reddit.layout.fullscreenreply

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun findButtonStyleFieldByName(name: String): FieldReference {
    val styleClass = ButtonStyleToStringFingerprint.classDef
    val toStringInstructions = ButtonStyleToStringFingerprint.method.implementation?.instructions
        ?: fail("Could not read ${styleClass.type}.toString")
    val payload = toStringInstructions.filterIsInstance<SwitchPayload>().singleOrNull()
        ?: fail("Could not find packed-switch in ${styleClass.type}.toString")
    val switchIdx = toStringInstructions.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    if (switchIdx == -1) fail("Could not find packed-switch in ${styleClass.type}.toString")

    val defaultString = buttonStyleDefaultString(styleClass.type, toStringInstructions, switchIdx)
    val clinit = styleClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: fail("Could not find <clinit> in ${styleClass.type}")
    val instructions = clinit.instructions
    val styleInits = buttonStyleInits(instructions, styleClass.type)

    val switchKeys = payload.switchElements.map { it.key }.toSet()
    val defaultKeys = styleInits.map { it.second }.filter { it !in switchKeys }
    if (defaultKeys.size != 1) {
        fail("Expected 1 non-switch button style in ${styleClass.type}.<clinit>, found ${defaultKeys.size}")
    }
    val switchNameToKey = buttonStyleNameToKey(styleClass.type, toStringInstructions, payload, switchIdx)
    if (switchNameToKey.size != payload.switchElements.size || defaultString in switchNameToKey) {
        fail("Duplicate button style name in ${styleClass.type}.toString")
    }
    val nameToKey = switchNameToKey + (defaultString to defaultKeys.single())
    if (nameToKey.size != styleInits.size) {
        fail("Expected ${styleInits.size} button style names in ${styleClass.type}.toString, found ${nameToKey.size}")
    }

    val targetKey = nameToKey[name]
        ?: fail("Could not find $name button style in ${styleClass.type}.toString")
    val matchingInits = styleInits.filter { it.second == targetKey }
    if (matchingInits.size != 1) {
        fail("Could not find $name button style ($targetKey) in ${styleClass.type}.<clinit>")
    }
    val invokeIdx = matchingInits.single().first
    return instructions.drop(invokeIdx + 1)
        .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: fail("Could not find SPUT_OBJECT for $name button style")
}

private fun buttonStyleDefaultString(
    styleType: String,
    toStringInstructions: List<Instruction>,
    switchIdx: Int,
): String =
    toStringInstructions.drop(switchIdx + 1)
        .takeWhile { it.opcode != Opcode.RETURN_OBJECT }
        .firstOrNull { it.opcode == Opcode.CONST_STRING }
        ?.let { ((it as ReferenceInstruction).reference as StringReference).string }
        ?: fail("Could not find default branch string in $styleType.toString")

private fun buttonStyleNameToKey(
    styleType: String,
    toStringInstructions: List<BuilderInstruction>,
    payload: SwitchPayload,
    switchIdx: Int,
): Map<String, Int> {
    val switchAddr = toStringInstructions[switchIdx].location.codeAddress
    val idxByCodeAddr = toStringInstructions.withIndex().associate { (i, ins) -> ins.location.codeAddress to i }
    return payload.switchElements.associate { element ->
        val targetIdx = idxByCodeAddr[switchAddr + element.offset]
            ?: fail("Could not resolve switch target for key ${element.key} in $styleType.toString")
        val caseString = toStringInstructions.drop(targetIdx)
            .takeWhile { it.opcode != Opcode.RETURN_OBJECT }
            .firstOrNull { it.opcode == Opcode.CONST_STRING }
            ?.let { ((it as ReferenceInstruction).reference as StringReference).string }
            ?: fail("Could not find string for switch key ${element.key} in $styleType.toString")
        caseString to element.key
    }
}

private fun buttonStyleInits(
    instructions: List<Instruction>,
    styleType: String,
): List<Pair<Int, Int>> =
    instructions.indices.mapNotNull { i ->
        val ref = instructions[i].invokeRefOrNull(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)
            ?: return@mapNotNull null
        val isInit = ref.definingClass == styleType &&
            ref.name == "<init>" &&
            ref.parameterTypes.map { it.toString() } == listOf("I")
        if (!isInit) return@mapNotNull null
        val argReg = instructions[i].registersUsed.getOrNull(1) ?: return@mapNotNull null
        val literal = literalFor(instructions, i, argReg) ?: return@mapNotNull null
        i to literal
    }

private fun literalFor(
    instructions: List<Instruction>,
    i: Int,
    argReg: Int,
): Int? =
    (maxOf(0, i - 2) until i).firstNotNullOfOrNull { prev ->
        val instr = instructions[prev]
        if ((instr as? OneRegisterInstruction)?.registerA == argReg) {
            (instr as? NarrowLiteralInstruction)?.narrowLiteral
        } else {
            null
        }
    }
