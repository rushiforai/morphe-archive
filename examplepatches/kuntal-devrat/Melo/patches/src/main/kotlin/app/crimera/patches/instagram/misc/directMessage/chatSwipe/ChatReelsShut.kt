/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */
package app.crimera.patches.instagram.misc.directMessage.chatSwipe

import app.crimera.patches.instagram.utils.bytecode.FlagLoad
import app.crimera.patches.instagram.utils.bytecode.freeLocalsAt
import app.crimera.patches.instagram.utils.bytecode.jumpTargets
import app.crimera.patches.instagram.utils.bytecode.methodsCalling
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SHUT_PATCH = "Swipe through a chat's reels"
internal const val MAY_OPEN = "$CHAT_REELS->mayOpen(Ljava/lang/Object;)Z"

private const val TEXT = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val PARSED_URI = "Landroid/net/Uri;"
private const val ANY_LIST = "Ljava/util/List;"
private const val CARD_LIST = "Lcom/google/common/collect/ImmutableList;"

internal class ChatReelOpener(
    val opener: MutableMethod,
    val index: Int,
    val wrapper: Int,
    val scratch: Int,
    val message: FieldReference,
    val media: FieldReference,
    val productMethod: MethodReference?,
    val productHolder: FieldReference?,
    val productField: FieldReference?,
    val cards: MethodReference,
    val firstCard: MethodReference,
    val link: FieldReference,
)

private fun refuseShut(detail: String): Nothing = throw PatchException("$SHUT_PATCH: $detail")

private fun Instruction.calledMethod(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.readField(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun MethodReference.takesOnly(vararg types: String) = parameterTypes.map(CharSequence::toString) == types.toList()

internal fun BytecodePatchContext.findChatReelOpener(read: FlagLoad, collector: ReelCollector): ChatReelOpener {
    val wrapper = collector.message.definingClass
    val message = collector.message
    val found = methodsCalling(read.type, read.name).filter { caller ->
        val takes = caller.parameterTypes.map(CharSequence::toString)
        AccessFlags.STATIC.isSet(caller.accessFlags) && caller.returnType == "V" && THREAD_KEY in takes && MESSAGE_ID in takes
    }.mapNotNull { opener -> readOpener(opener, wrapper, message) }
    val (opener, parts) = found.singleOrNull()
        ?: refuseShut("expected one chat opener that looks a message up and tests it for a reel, found ${found.size}")
    val where = "${opener.definingClass}->${opener.name}"
    if (parts.index in opener.jumpTargets()) refuseShut("something in $where jumps to just past its message lookup")
    val scratch = opener.freeLocalsAt(SHUT_PATCH, parts.index, 1, highest = 255).single()

    val checks = buildList {
        add(Triple(wrapper, "${message.name}", isPublicField(message)))
        add(Triple(message.type, "${parts.media.name}", isPublicField(parts.media)))
        if (parts.productMethod != null) {
            add(Triple(MEDIA, "${parts.productMethod.name}", isPublicMethod(parts.productMethod)))
        } else {
            val holder = parts.productHolder!!
            val field = parts.productField!!
            add(Triple(MEDIA, "${holder.name}", isPublicField(holder)))
            add(Triple(holder.type, "${field.name}", isPublicField(field)))
        }
        add(Triple(message.type, "${parts.cards.name}", isPublicMethod(parts.cards)))
        add(Triple(parts.firstCard.definingClass, "${parts.firstCard.name}", isPublicMethod(parts.firstCard)))
        add(Triple(parts.link.definingClass, "${parts.link.name}", isPublicField(parts.link)))
    }
    for ((owner, member, public) in checks) {
        if (!public) refuseShut("$owner->$member can't be read from the extension")
    }

    val takes = opener.parameterTypes.map(CharSequence::toString)
    val mutable = mutableClassDefBy(opener.definingClass).methods.single {
        it.name == opener.name && it.parameterTypes.map(CharSequence::toString) == takes
    }
    return ChatReelOpener(
        mutable, parts.index, parts.wrapper, scratch, message, parts.media,
        parts.productMethod, parts.productHolder, parts.productField,
        parts.cards, parts.firstCard, parts.link,
    )
}

private class OpenerParts(
    val index: Int,
    val wrapper: Int,
    val media: FieldReference,
    val productMethod: MethodReference?,
    val productHolder: FieldReference?,
    val productField: FieldReference?,
    val cards: MethodReference,
    val firstCard: MethodReference,
    val link: FieldReference,
)

private fun readOpener(opener: Method, wrapper: String, message: FieldReference): Pair<Method, OpenerParts>? {
    val code = opener.implementation?.instructions?.toList() ?: return null
    val lookup = code.indices.firstOrNull { at ->
        val call = code[at].calledMethod()
        code[at].opcode == Opcode.INVOKE_VIRTUAL && call != null && call.returnType == wrapper && call.takesOnly(TEXT) &&
            code.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    } ?: return null
    val held = (code[lookup + 1] as OneRegisterInstruction).registerA

    val typed = code.indices.firstNotNullOfOrNull { at -> productRead(code, at, message) } ?: return null
    val linked = code.indices.firstNotNullOfOrNull { at -> linkRead(code, at, message) } ?: return null
    return opener to OpenerParts(
        lookup + 2, held, typed.media, typed.productMethod, typed.productHolder, typed.productField,
        linked.first, linked.second, linked.third,
    )
}

private class ProductRead(
    val media: FieldReference,
    val productMethod: MethodReference?,
    val productHolder: FieldReference?,
    val productField: FieldReference?,
)

private fun before(from: Int) = (from - 1 downTo maxOf(0, from - 6))

private fun productRead(code: List<Instruction>, at: Int, message: FieldReference): ProductRead? {
    val call = code[at].calledMethod() ?: return null
    if (code[at].opcode != Opcode.INVOKE_STATIC || !call.takesOnly(TEXT) || call.returnType != PRODUCT_TYPE) {
        return null
    }
    val viaMethod = before(at).firstNotNullOfOrNull { near ->
        code[near].calledMethod()?.takeIf {
            code[near].opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == MEDIA && it.parameterTypes.isEmpty() && it.returnType == TEXT
        }?.let { near to it }
    }
    if (viaMethod != null) {
        val (named, product) = viaMethod
        val media = before(named).firstNotNullOfOrNull { near ->
            code[near].readField()?.takeIf {
                code[near].opcode == Opcode.IGET_OBJECT && it.definingClass == message.type && it.type == MEDIA
            }
        } ?: return null
        return ProductRead(media, product, null, null)
    }
    // IG 458+ reads Media's nested model holder field -> product_type string field.
    val (fieldAt, productField) = before(at).firstNotNullOfOrNull { near ->
        code[near].readField()?.takeIf {
            code[near].opcode == Opcode.IGET_OBJECT && it.type == TEXT
        }?.let { near to it }
    } ?: return null
    val (holderAt, productHolder) = before(fieldAt).firstNotNullOfOrNull { near ->
        code[near].readField()?.takeIf {
            code[near].opcode == Opcode.IGET_OBJECT && it.definingClass == MEDIA && it.type == productField.definingClass
        }?.let { near to it }
    } ?: return null
    val media = before(holderAt).firstNotNullOfOrNull { near ->
        code[near].readField()?.takeIf {
            code[near].opcode == Opcode.IGET_OBJECT && it.definingClass == message.type && it.type == MEDIA
        }
    } ?: return null
    return ProductRead(media, null, productHolder, productField)
}

private fun linkRead(code: List<Instruction>, at: Int, message: FieldReference): Triple<MethodReference, MethodReference, FieldReference>? {
    val call = code[at].calledMethod() ?: return null
    if (code[at].opcode != Opcode.INVOKE_STATIC || !call.takesOnly(TEXT) || call.returnType != PARSED_URI) return null
    fun loadsNear(text: String, reach: Int) = (at until minOf(code.size, at + reach)).any { near ->
        code[near].opcode == Opcode.CONST_STRING && (code[near] as ReferenceInstruction).reference.toString() == text
    }
    if (!loadsNear("reel", 12) || !loadsNear("reels", 16)) return null
    val (read, link) = before(at).firstNotNullOfOrNull { near ->
        code[near].readField()?.takeIf { code[near].opcode == Opcode.IGET_OBJECT && it.type == TEXT }?.let { near to it }
    } ?: return null
    fun castToCard(from: Int) = (from + 1 until read).any { near ->
        code[near].opcode == Opcode.CHECK_CAST && (code[near] as ReferenceInstruction).reference.toString() == link.definingClass
    }
    val (picked, firstCard) = before(read).firstNotNullOfOrNull { near ->
        code[near].calledMethod()?.takeIf {
            code[near].opcode == Opcode.INVOKE_STATIC && it.takesOnly(ANY_LIST) &&
                (it.returnType == link.definingClass || (it.returnType == OBJECT && castToCard(near)))
        }?.let { near to it }
    } ?: return null
    val cards = before(picked).firstNotNullOfOrNull { near ->
        code[near].calledMethod()?.takeIf {
            code[near].opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == message.type && it.parameterTypes.isEmpty() &&
                it.returnType == CARD_LIST
        }
    } ?: return null
    return Triple(cards, firstCard, link)
}

private fun BytecodePatchContext.isPublicField(field: FieldReference): Boolean {
    val owner = classDefByOrNull(field.definingClass) ?: return false
    val declared = owner.fields.singleOrNull { it.name == field.name && it.type == field.type } ?: return false
    return AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(declared.accessFlags)
}

private fun BytecodePatchContext.isPublicMethod(method: MethodReference): Boolean {
    val owner = classDefByOrNull(method.definingClass) ?: return false
    val declared = owner.methods.singleOrNull {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    } ?: return false
    return AccessFlags.PUBLIC.isSet(owner.accessFlags) && AccessFlags.PUBLIC.isSet(declared.accessFlags)
}

internal fun BytecodePatchContext.keepChatReelsShut(found: ChatReelOpener) {
    val opener = found.opener
    opener.addInstructionsWithLabels(
        found.index,
        """
            invoke-static/range { v${found.wrapper} .. v${found.wrapper} }, $MAY_OPEN
            move-result v${found.scratch}
            if-nez v${found.scratch}, :instagram
            return-void
        """,
        ExternalLabel("instagram", opener.getInstruction(found.index)),
    )
    val stubs = mutableClassDefBy(CHAT_REELS).methods
    fun bridge(name: String) = stubs.singleOrNull {
        it.name == name && it.parameterTypes.map(Any::toString) == listOf(OBJECT) && it.returnType == TEXT &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuseShut("the extension has no public static $name bridge")
    val message = found.message
    val opened = stubs.singleOrNull {
        it.name == "openedMessage" && it.parameterTypes.map(Any::toString) == listOf(OBJECT) && it.returnType == OBJECT &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: refuseShut("the extension has no public static openedMessage bridge")
    opened.addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${message.definingClass}
            iget-object p0, p0, $message
            return-object p0
        """.trimIndent(),
    )
    val castCard = if (found.firstCard.returnType == found.link.definingClass) "" else "check-cast p0, ${found.link.definingClass}"
    val readProduct = if (found.productMethod != null) {
        "invoke-virtual { p0 }, ${found.productMethod}"
    } else {
        """
            iget-object p0, p0, ${found.productHolder}
            if-eqz p0, :none
            iget-object p0, p0, ${found.productField}
            return-object p0
        """.trimIndent()
    }
    val sharedProductBody = if (found.productMethod != null) {
        """
            check-cast p0, ${message.definingClass}
            iget-object p0, p0, $message
            if-eqz p0, :none
            iget-object p0, p0, ${found.media}
            if-eqz p0, :none
            $readProduct
            move-result-object p0
            return-object p0
            :none
            const/4 p0, 0x0
            return-object p0
        """.trimIndent()
    } else {
        """
            check-cast p0, ${message.definingClass}
            iget-object p0, p0, $message
            if-eqz p0, :none
            iget-object p0, p0, ${found.media}
            if-eqz p0, :none
            $readProduct
            :none
            const/4 p0, 0x0
            return-object p0
        """.trimIndent()
    }
    bridge("sharedProduct").addInstructionsWithLabels(0, sharedProductBody)
    bridge("shareLink").addInstructionsWithLabels(
        0,
        """
            check-cast p0, ${message.definingClass}
            iget-object p0, p0, $message
            if-eqz p0, :none
            invoke-virtual { p0 }, ${found.cards}
            move-result-object p0
            if-eqz p0, :none
            invoke-static { p0 }, ${found.firstCard}
            move-result-object p0
            if-eqz p0, :none
            $castCard
            iget-object p0, p0, ${found.link}
            return-object p0
            :none
            const/4 p0, 0x0
            return-object p0
        """.trimIndent(),
    )
}
