package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.debug.DebugItem
import com.android.tools.smali.dexlib2.iface.debug.EndLocal
import com.android.tools.smali.dexlib2.iface.debug.LineNumber
import com.android.tools.smali.dexlib2.iface.debug.RestartLocal
import com.android.tools.smali.dexlib2.iface.debug.SetSourceFile
import com.android.tools.smali.dexlib2.iface.debug.StartLocal
import com.android.tools.smali.dexlib2.iface.instruction.DualReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchElement
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import com.android.tools.smali.dexlib2.iface.reference.CallSiteReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodHandleReference
import com.android.tools.smali.dexlib2.iface.reference.MethodProtoReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.iface.value.AnnotationEncodedValue
import com.android.tools.smali.dexlib2.iface.value.ArrayEncodedValue
import com.android.tools.smali.dexlib2.iface.value.BooleanEncodedValue
import com.android.tools.smali.dexlib2.iface.value.ByteEncodedValue
import com.android.tools.smali.dexlib2.iface.value.CharEncodedValue
import com.android.tools.smali.dexlib2.iface.value.DoubleEncodedValue
import com.android.tools.smali.dexlib2.iface.value.EncodedValue
import com.android.tools.smali.dexlib2.iface.value.EnumEncodedValue
import com.android.tools.smali.dexlib2.iface.value.FieldEncodedValue
import com.android.tools.smali.dexlib2.iface.value.FloatEncodedValue
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue
import com.android.tools.smali.dexlib2.iface.value.LongEncodedValue
import com.android.tools.smali.dexlib2.iface.value.MethodEncodedValue
import com.android.tools.smali.dexlib2.iface.value.NullEncodedValue
import com.android.tools.smali.dexlib2.iface.value.ShortEncodedValue
import com.android.tools.smali.dexlib2.iface.value.StringEncodedValue
import com.android.tools.smali.dexlib2.iface.value.TypeEncodedValue
import java.security.MessageDigest

/*
 * The canonical, decoded view of a method that the DEX stage compares: its fingerprint covers the entry
 * (class, name, prototype), flags, registers and ins, every instruction with its opcode, registers,
 * literal and resolved reference, the symbolic successors (as instruction indexes), payloads, the
 * half-open try ranges with their ordered typed handlers, debug events at their instruction indexes,
 * annotations and parameter names. Raw outs and other writer-only facts are not part of this view.
 */

/** The member key of [method] as the inventory writes it: name and prototype. */
internal fun memberKey(method: Method): String = method.name + "(" + method.parameterTypes.joinToString("") + ")" + method.returnType

/** One instruction as text without branch targets: opcode, registers, literal and resolved reference. */
internal fun instructionText(instruction: Instruction): String {
    val text = StringBuilder(instruction.opcode.name)
    when (instruction) {
        is FiveRegisterInstruction -> {
            val registers =
                listOf(
                    instruction.registerC,
                    instruction.registerD,
                    instruction.registerE,
                    instruction.registerF,
                    instruction.registerG,
                ).take(instruction.registerCount)
            text.append(registers.joinToString(",", " {", "}") { "v$it" })
        }
        is RegisterRangeInstruction -> text.append(" {v${instruction.startRegister}..${instruction.registerCount}}")
        else -> {
            if (instruction is OneRegisterInstruction) text.append(" v").append(instruction.registerA)
            if (instruction is TwoRegisterInstruction) text.append(",v").append(instruction.registerB)
            if (instruction is ThreeRegisterInstruction) text.append(",v").append(instruction.registerC)
        }
    }
    if (instruction is WideLiteralInstruction) text.append(" #").append(instruction.wideLiteral)
    if (instruction is ReferenceInstruction) text.append(" ").append(referenceText(instruction.reference))
    if (instruction is DualReferenceInstruction) text.append(" ").append(referenceText(instruction.reference2))
    return text.toString()
}

/** A resolved reference as text. Strings are quoted with their characters escaped. */
internal fun referenceText(reference: Reference): String = when (reference) {
    is StringReference -> quote(reference.string)
    is MethodReference ->
        reference.definingClass + "->" + reference.name + "(" + reference.parameterTypes.joinToString("") + ")" + reference.returnType
    is FieldReference -> reference.definingClass + "->" + reference.name + ":" + reference.type
    is TypeReference -> reference.type
    is MethodProtoReference -> "(" + reference.parameterTypes.joinToString("") + ")" + reference.returnType
    is MethodHandleReference -> "handle " + reference.methodHandleType + " " + referenceText(reference.memberReference)
    is CallSiteReference ->
        "callsite " + quote(reference.methodName) + " " + referenceText(reference.methodHandle) + " " +
            referenceText(reference.methodProto) + " " + reference.extraArguments.joinToString(",", "[", "]") { valueText(it) }
    else -> throw IllegalArgumentException("Unknown reference kind")
}

private fun quote(value: String): String {
    val text = StringBuilder("\"")
    value.forEach { char ->
        when {
            char == '"' || char == '\\' -> text.append('\\').append(char)
            char < ' ' || char > '~' -> text.append("\\u%04x".format(char.code))
            else -> text.append(char)
        }
    }
    return text.append('"').toString()
}

/** An encoded value as text. */
internal fun valueText(value: EncodedValue): String = when (value) {
    is StringEncodedValue -> quote(value.value)
    is IntEncodedValue -> "int ${value.value}"
    is LongEncodedValue -> "long ${value.value}"
    is ShortEncodedValue -> "short ${value.value}"
    is ByteEncodedValue -> "byte ${value.value}"
    is CharEncodedValue -> "char ${value.value.code}"
    is BooleanEncodedValue -> "boolean ${value.value}"
    is FloatEncodedValue -> "float ${java.lang.Float.floatToRawIntBits(value.value)}"
    is DoubleEncodedValue -> "double ${java.lang.Double.doubleToRawLongBits(value.value)}"
    is NullEncodedValue -> "null"
    is TypeEncodedValue -> "type ${value.value}"
    is FieldEncodedValue -> "field ${referenceText(value.value)}"
    is EnumEncodedValue -> "enum ${referenceText(value.value)}"
    is MethodEncodedValue -> "method ${referenceText(value.value)}"
    is ArrayEncodedValue -> value.value.joinToString(",", "[", "]") { valueText(it) }
    is AnnotationEncodedValue -> "@" + value.type + value.elements.sortedBy { it.name }.joinToString(",", "(", ")") { it.name + "=" + valueText(it.value) }
    else -> "value ${value.valueType}"
}

private fun annotationText(annotation: Annotation): String = "annotation ${annotation.visibility} ${annotation.type}" +
    annotation.elements.sortedBy { it.name }.joinToString(",", "(", ")") { it.name + "=" + valueText(it.value) }

/** The canonical token lines of [method], see the file comment. */
internal fun methodTokens(method: Method): List<String> {
    val tokens = ArrayList<String>()
    val parameterWords = method.parameterTypes.map { type -> if (type.toString() == "J" || type.toString() == "D") 2 else 1 }.sum()
    val ins = parameterWords + if (method.accessFlags and STATIC == 0) 1 else 0
    tokens += "method ${method.definingClass}->${memberKey(method)} flags=0x${Integer.toHexString(method.accessFlags)}"
    method.annotations.map(::annotationText).sorted().forEach { tokens += it }
    method.parameters.forEachIndexed { index, parameter ->
        tokens += "parameter $index ${parameter.type} ${parameter.name ?: "-"}"
        parameter.annotations.map(::annotationText).sorted().forEach { tokens += "parameter $index $it" }
    }
    val implementation = method.implementation ?: return tokens.also { it += "no-code" }
    val instructions = implementation.instructions.toList()
    val addresses = IntArray(instructions.size + 1)
    instructions.forEachIndexed { index, instruction -> addresses[index + 1] = addresses[index] + instruction.codeUnits }
    val indexAt = HashMap<Int, Int>()
    addresses.forEachIndexed { index, address -> indexAt[address] = index }
    fun index(address: Int): String = indexAt[address]?.toString() ?: "@$address"

    // Switch payload targets are relative to the switch that refers to the payload.
    val switchOf = HashMap<Int, Int>()
    instructions.forEachIndexed { index, instruction ->
        if (instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH) {
            switchOf[addresses[index] + (instruction as OffsetInstruction).codeOffset] = addresses[index]
        }
    }
    tokens += "registers ${implementation.registerCount} ins $ins instructions ${instructions.size}"
    instructions.forEachIndexed { index, instruction ->
        val line = StringBuilder("$index ").append(instructionText(instruction))
        if (instruction is OffsetInstruction) line.append(" ->").append(index(addresses[index] + instruction.codeOffset))
        when (instruction) {
            is SwitchPayload -> {
                val base = switchOf[addresses[index]]
                val elements = instruction.switchElements
                line.append(elements.joinToString(",", " [", "]") { element: SwitchElement -> "${element.key}->" + (base?.let { index(it + element.offset) } ?: "?") })
            }
            is ArrayPayload -> line.append(" width ${instruction.elementWidth}").append(instruction.arrayElements.joinToString(",", " [", "]"))
        }
        tokens += line.toString()
    }
    implementation.tryBlocks.forEach { tryBlock ->
        tokens += "try [${index(tryBlock.startCodeAddress)},${index(tryBlock.startCodeAddress + tryBlock.codeUnitCount)})" +
            tryBlock.exceptionHandlers.joinToString("") { " ${it.exceptionType ?: "*"}->${index(it.handlerCodeAddress)}" }
    }
    implementation.debugItems.forEach { tokens += "debug ${index(it.codeAddress)} ${debugText(it)}" }
    return tokens
}

private fun debugText(item: DebugItem): String = when (item) {
    is LineNumber -> "line ${item.lineNumber}"
    is StartLocal -> "start v${item.register} ${item.name} ${item.type} ${item.signature}"
    is EndLocal -> "end v${item.register}"
    is RestartLocal -> "restart v${item.register}"
    is SetSourceFile -> "source ${item.sourceFile}"
    else -> "type ${item.debugItemType}"
}

/** The SHA-256 of the canonical tokens of [method], as lowercase hex. */
internal fun fingerprint(method: Method): String = MessageDigest.getInstance("SHA-256")
    .digest(methodTokens(method).joinToString("\n").toByteArray(Charsets.UTF_8))
    .joinToString("") { "%02x".format(it) }

private const val STATIC = 0x8
