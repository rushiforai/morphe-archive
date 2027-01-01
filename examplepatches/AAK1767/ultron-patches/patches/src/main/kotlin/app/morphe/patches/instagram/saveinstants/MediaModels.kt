/*
 * Adapted from HushGram's ModelTypes and ModelFields (2026 HushGram contributors).
 * https://github.com/SysAdminDoc/HushGram/commit/c0460ef7565c
 */
package app.morphe.patches.instagram.saveinstants

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.instagram.misc.extension.classesLoadingString
import app.morphe.patches.instagram.misc.extension.stringLoadedAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal const val NAMED_MEDIA = "Lcom/instagram/feed/media/Media;"
internal const val NAMED_USER = "Lcom/instagram/user/model/User;"
private const val LIVE_TREE = "Lcom/instagram/pando/livetree/LiveTreeJNI;"
private const val BOXED_LONG = "Ljava/lang/Long;"

internal fun MethodReference.isLiveTreeCreate() = definingClass == LIVE_TREE && name == "create"

/** Instagram 458 obfuscates the model names but still constructs their trees from the schema names. */
internal fun BytecodePatchContext.mediaModel(namedType: String, schema: String): String {
    if (classDefByOrNull(namedType) != null) return namedType

    val models = classesLoadingString(schema).filter { model ->
        model.methods.filter { it.name == "<init>" }.any { constructor ->
            val code = constructor.implementation?.instructions?.toList().orEmpty()
            (1 until code.size).any { index ->
                code[index].methodReference()?.isLiveTreeCreate() == true &&
                    stringLoadedAt(code, index - 1) == schema
            }
        }
    }
    return models.singleOrNull()?.type
        ?: throw PatchException("$SAVE_INSTANTS_PATCH: expected one model for $schema, found ${models.size}")
}

internal fun Instruction.loadsLiteral(value: Int): Boolean =
    (opcode == Opcode.CONST || opcode == Opcode.CONST_16 || opcode == Opcode.CONST_HIGH16 || opcode == Opcode.CONST_4) &&
        (this as NarrowLiteralInstruction).narrowLiteral == value

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.readsTreeField() = methodReference()?.let {
    it.definingClass == LIVE_TREE && it.name.endsWith("ByHashCode")
} == true

/**
 * In 458 the model's static refresh reads each hash from its LiveTree and writes the result into
 * a holder. Find that assignment and prepare a getter on the model, which can access its holder.
 */
internal fun BytecodePatchContext.heldModelGetter(type: String, field: String, returns: String): MutableMethod? {
    val refreshes = classDefBy(type).methods.filter {
        AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
            it.parameterTypes.map(Any::toString) == listOf(type, "[I")
    }
    val reads = refreshes.flatMap { method ->
        val code = method.implementation?.instructions?.toList().orEmpty()
        code.indices.filter { code[it].loadsLiteral(field.hashCode()) }.mapNotNull { at ->
            val keyRegister = (code[at] as OneRegisterInstruction).registerA
            val read = (at + 1..minOf(at + 3, code.lastIndex)).firstOrNull {
                code[it].readsTreeField() && (code[it] as? FiveRegisterInstruction)?.registerD == keyRegister
            } ?: return@mapNotNull null
            val holder = (at - 1 downTo maxOf(0, at - 4)).firstNotNullOfOrNull { index ->
                code[index].fieldReference()?.takeIf {
                    code[index].opcode == Opcode.IGET_OBJECT && it.definingClass == type && it.type != LIVE_TREE
                }
            } ?: return@mapNotNull null
            val value = code.asSequence().drop(read + 1).takeWhile { !it.readsTreeField() }
                .filter { it.opcode == Opcode.IPUT_OBJECT || it.opcode == Opcode.IPUT_WIDE }
                .mapNotNull { it.fieldReference() }
                .firstOrNull { it.definingClass == holder.type } ?: return@mapNotNull null
            holder to value
        }
    }
    val (holder, value) = reads.singleOrNull() ?: return null
    val readValue = when {
        value.type == returns -> "iget-object v0, v0, $value"
        value.type == "J" && returns == BOXED_LONG -> """
            iget-wide v0, v0, $value
            invoke-static {v0, v1}, $BOXED_LONG->valueOf(J)$BOXED_LONG
            move-result-object v0
        """.trimIndent()
        else -> return null
    }
    val getter = ImmutableMethod(
        type, "saveInstants\$$field", emptyList(), returns,
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null,
        ImmutableMethodImplementation(3, emptyList(), null, null),
    ).toMutable()
    getter.addInstructions(0, """
        iget-object v0, p0, $holder
        if-nez v0, :read
        const/4 v0, 0x0
        return-object v0
        :read
        $readValue
        return-object v0
    """.trimIndent())
    return getter
}
