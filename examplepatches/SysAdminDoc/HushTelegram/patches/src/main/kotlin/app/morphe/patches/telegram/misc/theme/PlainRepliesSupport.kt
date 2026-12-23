/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val PLAIN_REPLIES = "$EXTENSION_PACKAGE/misc/PlainReplies;"
internal const val PLAIN_HOOK = "$PLAIN_REPLIES->plain(II)Z"
private const val MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"
private const val CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val GIFT_COLOR = "Lorg/telegram/tgnet/TLRPC\$TL_peerColorCollectible;"
private const val CONTACT_CARD = "Lorg/telegram/tgnet/TLRPC\$TL_messageMediaContact;"

/**
 * Where a reply line picks whose colors it takes: [at] the question which kind of line it is, [plain]
 * Telegram's own answer for a line with nobody's colors, and [picked] the message's color that
 * Telegram's color page is trying out, read into [scratch] from the register [message].
 */
internal class PlainRepliesSite(
    val method: MutableMethod,
    val at: Int,
    val plain: Int,
    private val message: Int,
    private val type: Int,
    private val scratch: Int,
    private val picked: String,
) {
    /** The same edit on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse() = insert(MutableMethod(ImmutableMethod.of(method)))

    fun apply() = insert(method)

    private fun insert(target: MutableMethod) = target.addInstructionsAtControlFlowLabel(at, """
        iget v$scratch, v$message, $picked
        invoke-static {v$scratch, v$type}, $PLAIN_HOOK
        move-result v$scratch
        if-nez v$scratch, :hush_plain
    """, ExternalLabel("hush_plain", target.getInstruction(plain)))
}

/** The plain answer's shape: no second or third color, the theme's line color, its tint and its name color. */
private val PLAIN_SHAPE = listOf(
    Opcode.IPUT_BOOLEAN, Opcode.IPUT_BOOLEAN,
    Opcode.SGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IPUT, Opcode.IPUT, Opcode.IPUT,
    Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IPUT,
    Opcode.SGET, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IPUT,
    Opcode.INVOKE_VIRTUAL, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
)

/** ReplyMessageLine.check(message, user, chat, theme colors, kind of line), whatever order the build has them in. */
internal fun Method.picksReplyColors(): Boolean {
    val takes = origParameterTypes
    return !AccessFlags.STATIC.isSet(accessFlags) && origReturnType == "I" && takes.size == 5 &&
        listOf(MESSAGE, USER, CHAT, "I").all { type -> takes.count { it == type } == 1 }
}

/**
 * ReplyMessageLine.check gives a reply, quote, code block, link preview or contact card its colors.
 * Once the odd cases are answered it asks whether the line is a reply, then looks up the person or
 * channel it takes the colors, pattern and emoji from, or falls to the theme's own color when
 * there's nobody. The hook sends it to that answer first. What follows stays Telegram's: white on
 * stickers, the theme's own color in your bubbles, and the code block's.
 */
internal fun BytecodePatchContext.resolvePlainReplies(): PlainRepliesSite {
    requireStatusMethod("plainReplies")
    controlHook(PLAIN_REPLIES, "plain", listOf("I", "I"), "Z")
    val lines = mutableListOf<Pair<String, Method>>()
    forEachClassMentioning(Mention.type(GIFT_COLOR) and Mention.type(CONTACT_CARD)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { it.picksReplyColors() }.forEach { lines += cls.type to it }
    }
    val (owner, found) = lines.singleOrNull() ?: throw PatchException("a reply's color lookup is missing or ambiguous (${lines.size})")
    val method = tgMutableClassDefBy(owner).methods.single {
        it.name == found.name && it.returnType == found.returnType && it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
    }
    val body = method.controlBody()
    val flow = ControlFlow.of(method)

    /** Whether [register] still holds the parameter of [type] at [index], in its own register or a copy made at the start. */
    fun holds(index: Int, register: Int, type: String): Boolean {
        val own = method.parameterRegisterNumber(method.origParameterTypes.indexOf(type))
        val from = flow.writesReaching(index, register)
        if (register == own) return from == setOf(-1)
        val copy = from.singleOrNull()?.takeIf { it >= 0 } ?: return false
        return body[copy].opcode in COPIES && body[copy].namedRegisters() == listOf(register, own) && flow.writesReaching(copy, own) == setOf(-1)
    }

    /** The message's try-out color read at [index] and checked for one, or null. */
    fun picked(index: Int): Instruction? = body.getOrNull(index)?.takeIf { read ->
        read.opcode == Opcode.IGET && read.controlField()?.let { it.origDefiningClass == MESSAGE && it.type == "I" } == true &&
            body.getOrNull(index + 1)?.let { it.opcode == Opcode.IF_GEZ && it.namedRegisters()[0] == read.namedRegisters()[0] } == true
    }

    val asks = body.indices.filter { i ->
        body[i].opcode == Opcode.IF_EQZ && picked(i + 1) != null && holds(i, body[i].namedRegisters()[0], "I") &&
            // Both answers start with the color Telegram's color page is trying out. A reply's asks for the kind of line once more first.
            flow.normal[i].filter { it != i + 1 }.singleOrNull()?.let { reply ->
                val again = body[reply].opcode == Opcode.IF_NEZ && body[reply].namedRegisters() == body[i].namedRegisters()
                picked(if (again) reply + 1 else reply)?.controlField() == picked(i + 1)?.controlField()
            } == true
    }
    val at = asks.singleOrNull() ?: throw PatchException("a reply's color lookup asks which kind of line it is another way (${asks.size})")
    val color = picked(at + 1)!!
    val message = color.namedRegisters()[1]
    if (!holds(at, message, MESSAGE)) throw PatchException("a reply's color lookup keeps its message somewhere else")

    val answers = body.indices.filter { i ->
        i + PLAIN_SHAPE.size <= body.size && PLAIN_SHAPE.indices.all { body[i + it].opcode == PLAIN_SHAPE[it] } &&
            body[i + 15].let { it.namedRegisters() == listOf(message) && it.call()?.let { call -> call.origDefiningClass == MESSAGE && call.returnType == "Z" } == true }
    }
    val plain = answers.singleOrNull() ?: throw PatchException("a reply's plain colors are missing or ambiguous (${answers.size})")
    val field = color.controlField()!!
    return PlainRepliesSite(method, at, plain, message, body[at].namedRegisters()[0],
        method.freeLocalsAt("a reply's color lookup", at, 1, listOf(plain)).single(), "${field.definingClass}->${field.name}:I")
}

private val COPIES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
