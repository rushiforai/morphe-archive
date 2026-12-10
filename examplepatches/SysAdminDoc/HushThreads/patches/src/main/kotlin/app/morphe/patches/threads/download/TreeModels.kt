/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Found by reading 458 and 457 (2026-12-08).
 */
package app.morphe.patches.threads.download

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The type name a post's model answers. 458 renamed the model class itself. */
internal const val POST_TYPE_NAME = "XDTMediaDict"

/** The type name a user's model answers. */
internal const val USER_TYPE_NAME = "XDTUserDict"

/** What every live tree model's constructor takes first, ahead of the object holding its data. */
private val TREE_MODEL_PARAMETERS = listOf(
    "Lcom/facebook/pando/NodeViewScope;",
    "Lcom/facebook/pando/TreeJNI;",
    "Lcom/instagram/common/session/UserSession;",
)

/** Whether this is a live tree model's constructor: the scope, the tree and the session, then the model's data. */
internal fun Method.isTreeModelConstructor() =
    name == "<init>" && parameterTypes.size > TREE_MODEL_PARAMETERS.size &&
        parameterTypes.take(TREE_MODEL_PARAMETERS.size).map { it.toString() } == TREE_MODEL_PARAMETERS

/** Whether this class's getTypeName() answers [typeName] and nothing else. */
internal fun ClassDef.answersTypeName(typeName: String) = methods.any { method ->
    method.name == "getTypeName" && method.parameterTypes.isEmpty() && method.returnType == "Ljava/lang/String;" &&
        method.implementation?.instructions?.toList()?.let { body ->
            body.size == 2 && body[1].opcode == Opcode.RETURN_OBJECT &&
                (body[0].opcode == Opcode.CONST_STRING || body[0].opcode == Opcode.CONST_STRING_JUMBO) &&
                ((body[0] as ReferenceInstruction).reference as StringReference).string == typeName
        } == true
}

/** Whether this class is the live tree model answering [typeName]. Its data's class answers the same name, but takes no tree. */
internal fun ClassDef.isTreeModel(typeName: String) = answersTypeName(typeName) && methods.any { it.isTreeModelConstructor() }

/**
 * A live tree model: the class [type], and its field [data] holding the object every field the
 * server sent is kept on. The model's getters are gone in 458, so callers read that object's
 * fields themselves, two reads, as the model's own field-by-hash readers do.
 */
internal class TreeModel(val type: String, val data: FieldReference) {
    val holder: String get() = data.type

    /** Reads [field], one of [holder]'s, off the model in [from] into [into]. Both registers have to be under v16. */
    fun read(field: FieldReference, into: String, from: String = into) =
        "iget-object $into, $from, $data\niget-object $into, $into, $field"
}

/**
 * The live tree model answering [typeName]: the one class whose getTypeName() answers it and whose
 * constructor takes a tree, and the field holding its data, the object the constructor takes
 * after the session. Both, and the model, have to be public, since the extension and hooks in
 * other packages read them. Anything else stops the patch naming [patch].
 */
internal fun BytecodePatchContext.treeModel(patch: String, typeName: String): TreeModel {
    val models = classDefByStrings(typeName, StringComparisonType.EQUALS).filter { it.isTreeModel(typeName) }.distinctBy { it.type }
    val model = models.singleOrNull() ?: throw PatchException(
        "$patch: expected one live tree model named $typeName, found " +
            if (models.isEmpty()) "none" else models.joinToString { it.type },
    )
    val holder = model.methods.filter { it.isTreeModelConstructor() }
        .map { it.parameterTypes[TREE_MODEL_PARAMETERS.size].toString() }.distinct().singleOrNull()
        ?: throw PatchException("$patch: ${model.type}'s constructors don't agree on the class holding its data")
    val data = model.fields.filter { it.type == holder && !AccessFlags.STATIC.isSet(it.accessFlags) }.singleOrNull()
        ?: throw PatchException("$patch: expected one field of ${model.type} holding its $holder")
    val holderClass = classDefBy(holder)
    if (!holderClass.answersTypeName(typeName)) throw PatchException("$patch: $holder, ${model.type}'s data, doesn't answer $typeName")
    if (!AccessFlags.PUBLIC.isSet(model.accessFlags) || !AccessFlags.PUBLIC.isSet(data.accessFlags) ||
        !AccessFlags.PUBLIC.isSet(holderClass.accessFlags)
    ) {
        throw PatchException("$patch: ${model.type}, its $holder or the field holding it isn't public")
    }
    return TreeModel(model.type, data)
}

/** The post's model, see [treeModel]. */
internal fun BytecodePatchContext.postModel(patch: String) = treeModel(patch, POST_TYPE_NAME)

/** The user's model, see [treeModel]. */
internal fun BytecodePatchContext.userModel(patch: String) = treeModel(patch, USER_TYPE_NAME)

/**
 * The field of [model]'s data holding the server's field [name], answering [type] when given. The
 * model hands a field to whoever asks by the Java hash of its name, through methods taking that
 * hash (and the model, when static) and switching on it; the case for [name] reads the data off
 * the model and the field off the data first thing. Every such case has to read the same field,
 * and it has to be public. None, or two, stop the patch naming [patch].
 */
internal fun BytecodePatchContext.modelField(patch: String, model: TreeModel, name: String, type: String? = null): FieldReference {
    val key = name.hashCode()
    val fields = classDefBy(model.type).methods.filter { it.readsByHash(model.type) }
        .flatMap { reader -> reader.casesFor(key).mapNotNull { reader.fieldReadAt(it, model) } }
        .distinctBy { it.toString() }
    val field = fields.singleOrNull() ?: throw PatchException(
        "$patch: expected one field ${model.type} answers $name with, found " +
            if (fields.isEmpty()) "none" else fields.joinToString(),
    )
    if (type != null && field.type != type) throw PatchException("$patch: ${model.type} answers $name with ${field.type}, not $type")
    val declared = classDefBy(model.holder).fields.singleOrNull { it.name == field.name && it.type == field.type }
    if (declared == null || !AccessFlags.PUBLIC.isSet(declared.accessFlags) || AccessFlags.STATIC.isSet(declared.accessFlags)) {
        throw PatchException("$patch: $field, which ${model.type} answers $name with, isn't a public field of its own")
    }
    return field
}

/** Whether this method hands out the model's fields by hash: `(I)Object`, or static `(model, I)Object`. */
private fun Method.readsByHash(model: String): Boolean {
    if (returnType != "Ljava/lang/Object;") return false
    val parameters = parameterTypes.map { it.toString() }
    return if (AccessFlags.STATIC.isSet(accessFlags)) parameters == listOf(model, "I") else parameters == listOf("I")
}

/** The index of each instruction a switch in this method jumps to for [key]. */
private fun Method.casesFor(key: Int): List<Int> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    val addresses = code.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    return code.indices.filter { code[it].opcode == Opcode.SPARSE_SWITCH || code[it].opcode == Opcode.PACKED_SWITCH }
        .flatMap { at ->
            val payload = code.getOrNull(addresses.indexOf(addresses[at] + (code[at] as OffsetInstruction).codeOffset)) as? SwitchPayload
            payload?.switchElements.orEmpty().filter { it.key == key }.map { addresses.indexOf(addresses[at] + it.offset) }
        }
        .filter { it >= 0 }
}

/** The field of [model]'s data read at [at]: the data off the model, then the field off the data in the same register. */
private fun Method.fieldReadAt(at: Int, model: TreeModel): FieldReference? {
    val code = implementation!!.instructions.toList()
    val data = code.getOrNull(at)?.takeIf { it.opcode == Opcode.IGET_OBJECT } ?: return null
    val field = code.getOrNull(at + 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT } ?: return null
    if (((data as ReferenceInstruction).reference as FieldReference).toString() != model.data.toString()) return null
    if ((field as TwoRegisterInstruction).registerB != (data as TwoRegisterInstruction).registerA) return null
    return ((field as ReferenceInstruction).reference as FieldReference).takeIf { it.definingClass == model.holder }
}
