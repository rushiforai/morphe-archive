/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.misc.metaai

import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.loadsConstStringContaining
import app.crimera.patches.instagram.utils.bytecode.readOnly
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val HIDE_META_AI_PATCH_NAME = "Hide Meta AI"
internal const val HIDE_META_AI_OWNER = "$PATCHES_DESCRIPTOR/metaai/HideMetaAiPatch"
internal const val HIDE_META_AI_CLASS = "$HIDE_META_AI_OWNER;"

internal const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
internal const val VIEW = "Landroid/view/View;"
internal const val STRING = "Ljava/lang/String;"
internal const val OBJECT = "Ljava/lang/Object;"

private const val CLIPS_NETEGO = "Lcom/instagram/api/schemas/ClipsNetego;"

internal class HookSite(
    val type: String,
    val name: String,
    val parameters: List<String>,
    val returnType: String,
    val moveResult: Int,
    val register: Int,
) {
    fun sameSiteAs(other: HookSite) =
        type == other.type && name == other.name && parameters == other.parameters && moveResult == other.moveResult
}

internal fun BytecodePatchContext.passThrough(site: HookSite, hook: String) {
    val method = mutableMethodOf(site.type, site.name, site.parameters, site.returnType)
    method.addInstructions(
        site.moveResult + 1,
        """
            invoke-static/range { v${site.register} .. v${site.register} }, $hook
            move-result-object v${site.register}
        """,
    )
}

internal fun BytecodePatchContext.mutableMethodOf(
    type: String,
    name: String,
    parameters: List<String>,
    returnType: String,
): MutableMethod = mutableClassDefBy(type).methods.single {
    it.name == name && it.returnType == returnType &&
        it.parameterTypes.map(CharSequence::toString) == parameters
}

internal fun Method.code(): List<Instruction> = readOnly().implementation?.instructions?.toList().orEmpty()

internal fun Method.constStrings(): Set<String> = code().mapNotNull { it.stringValue() }.toSet()

internal fun Instruction.stringValue(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun Instruction.methodRef(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldRef(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Instruction.typeOrRefText(): String? =
    (this as? ReferenceInstruction)?.reference?.toString()

internal fun Instruction.narrowLiteralOrNull(): Int? =
    (this as? NarrowLiteralInstruction)?.takeIf { opcode.setsRegister() }?.narrowLiteral

internal fun Instruction.arguments(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

internal fun Instruction.writesRegister(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

internal fun List<Instruction>.branchTarget(index: Int): Int? {
    val branch = getOrNull(index) as? OffsetInstruction ?: return null
    val address = take(index).sumOf { it.codeUnits } + branch.codeOffset
    var current = 0
    for (candidate in indices) {
        if (current == address) return candidate
        current += this[candidate].codeUnits
    }
    return null
}

internal fun BytecodePatchContext.enumConstantName(enumClass: com.android.tools.smali.dexlib2.iface.ClassDef, field: FieldReference): String? {
    val code = enumClass.methods.singleOrNull { it.name == "<clinit>" }?.code() ?: return null
    val stores = code.indices.filter { index ->
        val stored = code[index].fieldRef()
        code[index].opcode == Opcode.SPUT_OBJECT && stored?.definingClass == field.definingClass && stored.name == field.name
    }
    val store = stores.singleOrNull() ?: return null
    val constant = (code[store] as OneRegisterInstruction).registerA
    val construct = (store - 1 downTo 0).firstOrNull { index ->
        val called = code[index].methodRef()
        val receiver = code[index].arguments().firstOrNull()
        called?.name == "<init>" && called.definingClass == enumClass.type && receiver != null &&
            (receiver == constant || code.copiedInto(index, receiver) == constant)
    } ?: return null
    if ((construct until store).any { code[it].opcode == Opcode.SPUT_OBJECT }) return null
    val args = code[construct].arguments()
    if (args.size < 2) return null
    val nameReg = args[1]
    val load = (construct - 1 downTo 0).firstOrNull { index ->
        code[index].opcode.setsRegister() && (code[index] as? OneRegisterInstruction)?.registerA == nameReg
    } ?: return null
    return code[load].stringValue()
}

private fun List<Instruction>.copiedInto(index: Int, register: Int): Int? {
    val write = (index - 1 downTo 0).firstOrNull { at ->
        this[at].opcode.setsRegister() && (this[at] as? OneRegisterInstruction)?.registerA == register
    } ?: return null
    val move = this[write]
    val copies = move.opcode == Opcode.MOVE_OBJECT || move.opcode == Opcode.MOVE_OBJECT_FROM16 || move.opcode == Opcode.MOVE_OBJECT_16
    return if (copies) (move as TwoRegisterInstruction).registerB else null
}

internal fun refuseMetaAi(detail: String): Nothing = throw PatchException("$HIDE_META_AI_PATCH_NAME: $detail")

internal fun BytecodePatchContext.filterMetaAiFeedItems(
    filterDescriptor: String,
    kinds: List<String>,
) {
    val matches = Fingerprint(
        returnType = OBJECT,
        parameters = listOf("L"),
        filters = listOf(string("media_or_ad")),
        custom = { method, _ -> method.loadsConstStringContaining("clips_netego") },
    ).matchAllOrNull().orEmpty()
    val parser = matches.singleOrNull()?.originalMethod
        ?: refuseMetaAi("expected 1 feed item parser, found ${matches.size}")

    val itemTypes = parser.code()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as ReferenceInstruction).reference as? TypeReference)?.type }
        .distinct()
        .filter { type -> classDefByOrNull(type)?.fields?.any { it.type == CLIPS_NETEGO } == true }
    val itemType = itemTypes.singleOrNull()
        ?: refuseMetaAi("expected 1 feed item class with $CLIPS_NETEGO field, found $itemTypes")

    val enumFields = classDefBy(itemType).fields
        .filter { !AccessFlags.STATIC.isSet(it.accessFlags) }
        .mapNotNull { field -> classDefByOrNull(field.type)?.takeIf { it.superclass == "Ljava/lang/Enum;" } }
    val holders = enumFields.map { enumClass ->
        val names = enumClass.methods.filter { it.name == "<clinit>" }
            .flatMap { it.constStrings() }
            .toSet()
        enumClass.type to kinds.filter { it in names }
    }.filter { it.second.isNotEmpty() }
    if (holders.size != 1 || holders.single().second != kinds) {
        refuseMetaAi("expected one enum field of $itemType naming $kinds, found $holders")
    }

    val helpers = mutableClassDefBy(itemType).methods.filter { method ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == itemType &&
            method.parameterTypes.size == 1 &&
            method.code().any { it.methodRef()?.name == "parseFromJsonParser" }
    }
    val helper = helpers.singleOrNull()
        ?: refuseMetaAi("expected 1 static JSON parse helper on $itemType, found ${helpers.size}")
    val returns = helper.code().withIndex()
        .filter { it.value.opcode == Opcode.RETURN_OBJECT }
        .map { it.index to (it.value as OneRegisterInstruction).registerA }
    if (returns.isEmpty()) refuseMetaAi("${helper.definingClass}->${helper.name} returns no object")

    returns.asReversed().forEach { (index, register) ->
        helper.addInstructionsAtControlFlowLabel(
            index,
            """
                invoke-static { v$register }, $filterDescriptor
                move-result-object v$register
                check-cast v$register, $itemType
            """,
        )
    }
}
