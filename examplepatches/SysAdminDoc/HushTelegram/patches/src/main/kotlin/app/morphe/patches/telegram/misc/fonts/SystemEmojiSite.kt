/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.fonts

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

internal const val SYSTEM_EMOJI = "$EXTENSION_PACKAGE/misc/SystemEmoji;"
internal const val EMOJI = "Lorg/telegram/messenger/Emoji;"
internal const val EMOJI_DATA = "Lorg/telegram/messenger/EmojiData;"
internal const val EMOJI_PACK = "Lorg/telegram/messenger/EmojiPack;"
internal const val GET_EMOJI = "$EMOJI_PACK->getEmoji(II)Landroid/graphics/Bitmap;"
internal const val EMOJI_PICTURES = "$EMOJI->emojiBmp:[[Landroid/graphics/Bitmap;"
internal const val EMOJI_CODES = "$EMOJI_DATA->data:[[Ljava/lang/String;"
internal const val FIX_EMOJI = "$EMOJI->fixEmoji(Ljava/lang/String;)Ljava/lang/String;"
private const val PICTURE = "Landroid/graphics/Bitmap;"
private const val CODE = "Ljava/lang/String;"
private val ZEROS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

/**
 * Where an emoji picture Telegram unpacked sits in register [picture] at instruction [store] of
 * [method], on its way into Emoji.emojiBmp[[page]][[index]]. The hook goes in front of the store,
 * reads the emoji the picture shows into [code], and keeps the picture the switch answers.
 */
internal class SystemEmojiSite(
    val method: MutableMethod,
    val store: Int,
    val page: Int,
    val index: Int,
    val picture: Int,
    val code: Int,
) {
    fun insert(target: MutableMethod = method) = target.addInstructionsAtControlFlowLabel(store, """
        sget-object v$code, $EMOJI_CODES
        aget-object v$code, v$code, v$page
        aget-object v$code, v$code, v$index
        invoke-static {v$code}, $FIX_EMOJI
        move-result-object v$code
        invoke-static {v$code, v$picture}, $SYSTEM_EMOJI->image($CODE$PICTURE)$PICTURE
        move-result-object v$picture
    """)
}

/**
 * Telegram 13.4 unpacks each emoji picture from its pack the first time the emoji shows, in a small
 * task that calls EmojiPack.getEmoji(page, index) and keeps what it answers in
 * Emoji.emojiBmp[page][index] for every draw after. Every emoji drawn from Telegram's pictures
 * comes through there: messages, the chat list, the message box, the emoji keyboard and reactions.
 * EmojiData.data[page][index] is the emoji that picture shows, the table Emoji builds its lookup
 * from, so the hook reads it there, adds the variation selector Telegram leaves out the way
 * Emoji.fixEmoji does for the keyboard, and hands both to the switch.
 *
 * Animated and custom emoji draw from their own documents and never come here, and the spans stay
 * Telegram's, so a message of only emoji is still sized as one. Stock's own system emoji setting
 * drops the spans where the text is built instead, which leaves the keyboard alone and loses that.
 */
internal fun BytecodePatchContext.resolveSystemEmoji(): SystemEmojiSite {
    requireStatusMethod("systemEmoji")
    controlHook(SYSTEM_EMOJI, "image", listOf(CODE, PICTURE), PICTURE)
    requireReachable(EMOJI_CODES, true)
    requireReachable(FIX_EMOJI, true)

    val callers = mutableListOf<String>()
    forEachClassMentioning(Mention.reference(GET_EMOJI)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { method -> method.controlBody().any { it.controlRef() == GET_EMOJI } }.mapTo(callers) { it.toString() }
    }
    val key = callers.controlSingle("emoji picture loader")
    val method = tgMutableClassDefBy(key.substringBefore("->")).methods.single { it.toString() == key }
    val body = method.controlBody()

    val call = body.indices.filter { body[it].controlRef() == GET_EMOJI }.controlSingle("emoji picture load")
    val arguments = body[call].namedRegisters()
    controlShape(arguments.size == 3 && body.getOrNull(call + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT,
        "the emoji picture loader drops the picture it unpacks")
    val (page, index) = arguments.drop(1)
    val picture = body[call + 1].namedRegisters().single()

    // The picture goes in by the page and place it was unpacked from.
    val store = body.indices.filter { body[it].opcode == Opcode.SGET_OBJECT && body[it].controlRef() == EMOJI_PICTURES }
        .controlSingle("emoji picture store")
    val row = body.getOrNull(store + 1)
    val put = body.getOrNull(store + 2)
    val pages = body[store].namedRegisters().single()
    controlShape(row?.opcode == Opcode.AGET_OBJECT && row.namedRegisters().drop(1) == listOf(pages, page) &&
        put?.opcode == Opcode.APUT_OBJECT && put.namedRegisters() == listOf(picture, row.namedRegisters()[0], index),
        "the emoji picture loader no longer keeps the picture by its page and place")

    // What reaches the store is the unpacked picture, or nothing when unpacking failed, and the
    // page and place are still the ones it was unpacked from.
    val flow = ControlFlow.of(method)
    controlShape(flow.writesReaching(store, picture).all { it == call + 1 || body.getOrNull(it)?.isZero() == true },
        "the emoji picture loader keeps something other than the picture it unpacked")
    controlShape(flow.writesReaching(store, page) == flow.writesReaching(call, page) &&
        flow.writesReaching(store, index) == flow.writesReaching(call, index),
        "the emoji picture loader keeps the picture somewhere other than where it unpacked it from")
    controlShape(picture <= 15, "the emoji picture loader holds the picture past v15")

    val (code) = method.freeLocalsAt("Use system emoji", store, 1, highest = 15)
    return SystemEmojiSite(method, store, page, index, picture, code)
}

private fun Instruction.isZero() = opcode in ZEROS && (this as? WideLiteralInstruction)?.wideLiteral == 0L
