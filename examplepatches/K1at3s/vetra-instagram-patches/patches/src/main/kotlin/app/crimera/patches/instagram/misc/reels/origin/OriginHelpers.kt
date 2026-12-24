/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported via crimera/piko#2476 (PrathxmOp) and adapted for Melo.
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.reels.origin

import app.crimera.patches.instagram.entity.decoder.MEDIA_CLASS_NAME
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.bytecode.classesLoadingString
import app.crimera.patches.instagram.utils.bytecode.loadsString
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import java.util.logging.Logger

internal val patchLog: Logger = Logger.getLogger("app.crimera.patches.instagram.reels.origin")

internal const val REEL_ORIGIN = "$PATCHES_DESCRIPTOR/reels/ReelOrigin;"
internal const val REEL_ORIGIN_MEDIA = "$PATCHES_DESCRIPTOR/reels/ReelOriginMedia;"
private const val STRING = "Ljava/lang/String;"
private const val LIVE_TREE_CREATE =
    "Lcom/instagram/pando/livetree/LiveTreeJNI;->create(Ljava/lang/String;Ljava/lang/String;Lcom/instagram/pando/livetree/SupportedFieldsJNI;)Lcom/instagram/pando/livetree/LiveTreeJNI;"

internal const val OPEN_PROFILE_PAGE = "open_profile_page"
internal const val SHORT_DRAMA_PROFILE = "profile_short_drama"

internal fun Instruction.namedRegisters(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is ThreeRegisterInstruction -> listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}

private fun Method.isStringPool(): Boolean =
    AccessFlags.STATIC.isSet(accessFlags) && returnType == STRING && parameterTypes.map(Any::toString) == listOf("I")

internal fun BytecodePatchContext.authorProfileOpeners(): List<Method> =
    classesLoadingString(SHORT_DRAMA_PROFILE).flatMap { it.methods }
        .filter { !it.isStringPool() && loadsString(it, SHORT_DRAMA_PROFILE) && loadsString(it, OPEN_PROFILE_PAGE) }

private fun Instruction.loadsLiteral(value: Int): Boolean =
    (opcode == Opcode.CONST || opcode == Opcode.CONST_16 || opcode == Opcode.CONST_HIGH16 || opcode == Opcode.CONST_4) &&
        (this as NarrowLiteralInstruction).narrowLiteral == value

internal fun BytecodePatchContext.pandoGetter(patch: String, type: String, field: String, returns: String): Method {
    val key = field.hashCode()
    val getters = classDefBy(type).methods.filter { method ->
        method.parameterTypes.isEmpty() && method.returnType == returns && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any { it.loadsLiteral(key) } == true
    }
    return getters.singleOrNull() ?: throw PatchException(
        "$patch: expected one getter on $type answering $returns for $field, found " +
            if (getters.isEmpty()) "none" else getters.joinToString { it.name },
    )
}

internal fun BytecodePatchContext.mediaIdGetter(): Method? {
    val mediaType = MEDIA_CLASS_NAME
    val media = classDefByOrNull(mediaType) ?: return null
    fun gettable(method: Method) = method.parameterTypes.isEmpty() && method.returnType == STRING &&
        AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags)
    media.methods.filter { it.name == "getId" && gettable(it) }.let { if (it.isNotEmpty()) return it.singleOrNull() }
    val idFields = media.methods.filter { it.name == "<init>" }.mapNotNull { init ->
        val code = init.implementation?.instructions?.toList() ?: return@mapNotNull null
        val create = code.indexOfFirst { (it as? ReferenceInstruction)?.reference?.toString() == LIVE_TREE_CREATE }
        if (create < 0) return@mapNotNull null
        val id = (code[create] as? FiveRegisterInstruction)?.registerD ?: return@mapNotNull null
        code.drop(create + 1).firstOrNull { step ->
            step.opcode == Opcode.IPUT_OBJECT && (step as TwoRegisterInstruction).registerA == id &&
                ((step as ReferenceInstruction).reference as FieldReference).let { it.definingClass == mediaType && it.type == STRING }
        }?.let { ((it as ReferenceInstruction).reference as FieldReference).name }
    }.toSet()
    val field = idFields.singleOrNull() ?: return null
    return media.methods.filter { method ->
        val code = method.implementation?.instructions?.filter { it.opcode != Opcode.NOP } ?: return@filter false
        gettable(method) && code.size == 2 && code[0].opcode == Opcode.IGET_OBJECT && code[1].opcode == Opcode.RETURN_OBJECT &&
            ((code[0] as ReferenceInstruction).reference as FieldReference).let { it.definingClass == mediaType && it.name == field }
    }.singleOrNull()
}

private fun BytecodePatchContext.writeBridge(patch: String, name: String, receiver: String, call: String): () -> Unit {
    val stub = mutableClassDefBy(REEL_ORIGIN_MEDIA).methods.singleOrNull {
        it.name == name && AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.parameterTypes.map(Any::toString) == listOf("Ljava/lang/Object;")
    } ?: throw PatchException("$patch: $REEL_ORIGIN_MEDIA has no static $name(Object)")
    return {
        if (stub.implementation!!.instructions.first().opcode != Opcode.CHECK_CAST) {
            stub.addInstructions(
                0,
                """
                    check-cast p0, $receiver
                    $call
                    move-result-object p0
                    return-object p0
                """,
            )
        }
    }
}

private fun virtual(getter: Method) = "invoke-virtual {p0}, ${getter.definingClass}->${getter.name}()${getter.returnType}"

internal fun BytecodePatchContext.mediaIdBridge(patch: String): () -> Unit {
    val mediaType = MEDIA_CLASS_NAME
    val mediaId = mediaIdGetter() ?: return {}
    return writeBridge(patch, "mediaId", mediaType, virtual(mediaId))
}

internal fun BytecodePatchContext.mediaTypeBridge(patch: String): () -> Unit {
    val mediaType = MEDIA_CLASS_NAME
    val type = try {
        pandoGetter(patch, mediaType, "media_type", "Ljava/lang/Integer;")
    } catch (_: PatchException) {
        // IG 458+ dispatches model fields through Media's modelValue(I) accessor, which ReelOriginMedia reads via Entity.
        return {}
    }
    return writeBridge(patch, "mediaType", mediaType, virtual(type))
}

internal fun BytecodePatchContext.activeTrialBridge(patch: String): () -> Unit {
    val mediaType = MEDIA_CLASS_NAME
    val trial = pandoGetter(patch, mediaType, "is_active_trial", "Ljava/lang/Boolean;")
    return writeBridge(patch, "activeTrial", mediaType, virtual(trial))
}
