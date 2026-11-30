package app.bin0culars.patches.reddit.layout.fullscreenreply

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun fail(msg: String): Nothing = throw PatchException(msg)

internal fun findDrawIconRef(instructions: List<Instruction>): MethodReference {
    val drawIconShape = listOf(null, "Ljava/lang/String;", null, "J", "Z", null, "I", "I")
    val distinct = instructions.mapNotNull { instr ->
        val ref = instr.invokeRefOrNull(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) ?: return@mapNotNull null
        val params = ref.parameterTypes.map { it.toString() }
        if (ref.returnType == "V" && matchesSignature(params, drawIconShape)) ref else null
    }.distinctBy { it.toSmali() }
    if (distinct.size != 1) fail("Expected 1 distinct drawIcon method in ReplyPreview, found ${distinct.size}")
    return distinct.first()
}

internal fun findPaddingRef(instructions: List<Instruction>, modifierType: String): MethodReference {
    val paddingShape = listOf(modifierType, "F", "F", "F", "F", "I")
    val distinct = instructions.mapNotNull { instr ->
        val ref = instr.invokeRefOrNull(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) ?: return@mapNotNull null
        val params = ref.parameterTypes.map { it.toString() }
        if (ref.returnType == modifierType && matchesSignature(params, paddingShape)) ref else null
    }.distinctBy { it.toSmali() }
    if (distinct.size != 1) fail("Expected 1 distinct padding method in ReplyPreview, found ${distinct.size}")
    return distinct.first()
}

internal fun findEmptyModifierField(instructions: List<Instruction>, modifierType: String): FieldReference =
    instructions.firstNotNullOfOrNull { instr ->
        val fieldRef = (instr as? ReferenceInstruction)
            ?.takeIf { instr.opcode == Opcode.SGET_OBJECT }
            ?.reference as? FieldReference
        val classDef = fieldRef
            ?.takeIf { it.type == it.definingClass }
            ?.let { classDefByOrNull(it.definingClass) }
        fieldRef?.takeIf { classDef != null && classDef.interfaces.contains(modifierType) }
    } ?: fail("Could not find empty Modifier SGET_OBJECT implementing $modifierType")

internal fun findQuoteIconField(iconType: String): FieldReference {
    val literalIdx = QuoteIconFingerprint.instructionMatches.first().index
    val iconField = QuoteIconFingerprint.method.instructions
        .drop(literalIdx + 1)
        .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: fail("Could not find SPUT_OBJECT after icon_quote_start literal")
    if (iconField.type != iconType) {
        fail("Expected quote icon type $iconType, found ${iconField.type}")
    }
    return iconField
}

internal fun findSecondaryButtonStyleField(): FieldReference {
    val styleClass = ButtonStyleToStringFingerprint.classDef
    val clinit = styleClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: fail("Could not find <clinit> in ${styleClass.type}")
    val instructions = clinit.instructions
    val invokeIdx = instructions.indices.firstOrNull { i ->
        val ref = instructions[i].invokeRefOrNull(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)
            ?: return@firstOrNull false
        val isInit = ref.definingClass == styleClass.type &&
            ref.name == "<init>" &&
            ref.parameterTypes.map { it.toString() } == listOf("I")
        if (!isInit) return@firstOrNull false
        val argReg = instructions[i].registersUsed.getOrNull(1) ?: return@firstOrNull false
        (maxOf(0, i - 2) until i).any { prev ->
            (instructions[prev] as? OneRegisterInstruction)?.registerA == argReg &&
                (instructions[prev] as? NarrowLiteralInstruction)?.narrowLiteral == 7
        }
    } ?: fail("Could not find Secondary button style (7) in ${styleClass.type}.<clinit>")
    return instructions.drop(invokeIdx + 1)
        .firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?.let { (it as? ReferenceInstruction)?.reference as? FieldReference }
        ?: fail("Could not find SPUT_OBJECT for Secondary button style")
}

internal fun findTextComposableRef(): MethodReference {
    val literalIdx = TextCallSiteFingerprint.instructionMatches.first().index
    return TextCallSiteFingerprint.method.instructions
        .drop(literalIdx + 1)
        .firstNotNullOfOrNull { instr ->
            val ref = instr.invokeRefOrNull(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
                ?: return@firstNotNullOfOrNull null
            val isText = ref.returnType == "V" &&
                ref.parameterTypes.size == 21 &&
                ref.parameterTypes[0].toString() == "Ljava/lang/String;"
            if (isText) ref else null
        } ?: fail("Could not find Text composable after pro_landing_sign_up_cta")
}
