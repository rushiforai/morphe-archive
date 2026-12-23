/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.sendas

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.freeLocalsAt
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val MESSAGE_BAR = "$EXTENSION_PACKAGE/misc/MessageBar;"
internal const val GIFT_HOOK = "$MESSAGE_BAR->gift(I)Z"
internal const val SLASH_HOOK = "$MESSAGE_BAR->slash(I)Z"
internal const val BELL_HOOK = "$MESSAGE_BAR->bell(I)Z"
private const val MEGAGROUP = "Lorg/telegram/tgnet/TLRPC\$Chat;->megagroup:Z"
private const val SET_VISIBILITY = "Landroid/widget/ImageView;->setVisibility(I)V"

/**
 * One button's decision in [method], held in v[answer] and asked about before instruction [at].
 * Without [hides] the hook's answer replaces it. With it, a yes goes to [hides], where Telegram
 * leaves the button out, by way of v[scratch].
 */
internal class MessageBarEdit(
    val method: MutableMethod, val hook: String, val at: Int, val answer: Int, val hides: Int? = null, val scratch: Int = answer,
) {
    fun insert(target: MutableMethod) {
        val ask = "invoke-static {v$answer}, $hook\nmove-result v$scratch"
        if (hides == null) target.addInstructionsAtControlFlowLabel(at, ask)
        else target.addInstructionsAtControlFlowLabel(at, "$ask\nif-nez v$scratch, :hush_hidden",
            ExternalLabel("hush_hidden", target.getInstruction(hides)))
    }
}

internal class MessageBarSite(val edits: List<MessageBarEdit>) {
    /** The same edits on copies, so a smali problem refuses before the app is touched. */
    fun rehearse() = edits.forEach { it.insert(MutableMethod(ImmutableMethod.of(it.method))) }
    fun apply() = edits.forEach { it.insert(it.method) }
}

/**
 * The message box settles each of these buttons in a method of its own and only then builds, shows
 * or hides it, so all three are asked about where the answer is ready and nothing has read it yet.
 */
internal fun BytecodePatchContext.resolveMessageBar(): MessageBarSite {
    requireStatusMethod("messageBarButtons")
    for (hook in listOf("gift", "slash", "bell")) controlHook(MESSAGE_BAR, hook, listOf("I"), "Z")
    val updaters = tgMutableClassDefBy(ENTER_VIEW).methods.filter { m ->
        !AccessFlags.STATIC.isSet(m.accessFlags) && m.origReturnType == "V" && m.parameterTypes.map { it.toString() } == listOf("Z")
    }
    fun updater(what: String, holds: (List<Instruction>) -> Boolean) = updaters.filter { holds(it.controlBody()) }.controlSingle("the message box's $what")
    val edits = listOf(
        giftDecision(updater("gift button") { body -> body.any { it.controlString() == "show_gift_for_" } }),
        slashDecision(updater("bot commands button") { body -> body.any { it.controlString() == SLASH_LABEL } && body.any { it.controlString() == KEYBOARD_LABEL } }),
        bellDecision(updater("bell") { body -> body.any { it.controlString() == "silent_" } && body.any { it.controlRef() == MEGAGROUP } }),
    )
    controlShape(edits.map { it.method }.distinct().size == edits.size, "the message box settles two buttons in one method")
    controlShape(edits.all { it.answer <= 15 && it.scratch <= 15 }, "a message box button is settled past the registers a call can name")
    return MessageBarSite(edits)
}

private const val SLASH_LABEL = "AccDescrBotCommands"
private const val KEYBOARD_LABEL = "AccDescrBotKeyboard"

/** updateGiftButton: hidden, the birthday hint beside the button goes too, and a button never built stays unbuilt. */
private fun giftDecision(method: MutableMethod): MessageBarEdit {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    // if (!visible && birthdayHint != null) birthdayHint.hide(true); if (!visible && giftButton == null) return;
    val at = body.indices.filter { i ->
        i + 4 < body.size && body[i].opcode == Opcode.IF_NEZ && body[i + 4].opcode == Opcode.IF_NEZ &&
            body[i].namedRegisters() == body[i + 4].namedRegisters() && flow.normal[i].sorted() == listOf(i + 1, i + 4) &&
            body[i + 1].opcode == Opcode.IGET_OBJECT && body[i + 2].opcode == Opcode.IF_EQZ && flow.normal[i + 2].sorted() == listOf(i + 3, i + 4) &&
            body[i + 3].opcode == Opcode.INVOKE_VIRTUAL
    }.controlSingle("the gift button's decision")
    val shown = body[at].namedRegisters().single()
    method.requireSettled(at, shown, "the gift button")
    return MessageBarEdit(method, GIFT_HOOK, at, shown)
}

/** updateBotButton: a bot's keyboard comes first, then the slash, which a chat with the Menu button leaves out. */
private fun slashDecision(method: MutableMethod): MessageBarEdit {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val keyboard = body.indices.filter { body[it].controlString() == KEYBOARD_LABEL }.controlSingle("the bot keyboard's label")
    val slash = body.indices.filter { body[it].controlString() == SLASH_LABEL }.controlSingle("the bot commands label")
    // Plus adds a check of its own after Telegram's, and both leave the button out at one place.
    val checks = (keyboard + 1 until slash).filter { i -> body[i].opcode == Opcode.IF_NEZ && flow.normal[i].any { it > slash } }
    val hides = checks.map { i -> flow.normal[i].single { it > slash } }.distinct().controlSingle("where the bot commands button is left out")
    val at = checks.first()
    controlShape(body.getOrNull(at - 1)?.opcode in GOTOS && body[hides].opcode == Opcode.IGET_OBJECT && body[hides + 1].opcode == Opcode.IF_EQZ &&
        body[hides + 2].controlRef() == SET_VISIBILITY, "the bot commands button is left out another way")
    val menu = body[at].namedRegisters().single()
    controlShape(flow.writesReaching(at, menu).all { it >= 0 && body[it].opcode in SETTLES }, "the chat's Menu button is decided another way")
    val scratch = method.freeLocalsAt("Message box buttons", at, 1, listOf(hides)).single()
    return MessageBarEdit(method, SLASH_HOOK, at, menu, hides, scratch)
}

/**
 * updateScheduleButton: keeps whether you can post in the channel, then shows the bell by the same
 * answer. Plus can turn a no back into a yes after that, so the hook waits for the last word on it.
 */
private fun bellDecision(method: MutableMethod): MessageBarEdit {
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val store = body.indices.filter { body[it].controlRef() == MEGAGROUP }.mapNotNull { read ->
        (read + 1..minOf(read + 8, body.lastIndex)).firstOrNull { body[it].opcode == Opcode.IPUT_BOOLEAN }
    }.controlSingle("the bell's channel check")
    val posts = body[store].namedRegisters()[0]
    controlShape(flow.writesReaching(store, posts).let { from -> from.size == 2 && from.all { it >= 0 && body[it].opcode in SETTLES } },
        "the bell is settled another way")
    val shows = (store + 1 until body.size).filter { body[it].opcode == Opcode.IF_EQZ && body[it].namedRegisters() == listOf(posts) }
    controlShape(shows.size >= 2, "the bell no longer shows by the channel check")
    val at = (store until shows.first()).last { it == store || body[it].writes(posts) } + 1
    controlShape(flow.writesReaching(at, posts).all { it >= 0 && body[it].opcode in SETTLES } &&
        (0 until at).none { i -> flow.normal[i].any { it > at } }, "the bell's answer is kept another way")
    return MessageBarEdit(method, BELL_HOOK, at, posts)
}

/** Throws unless v[register] is a yes or a no from two places at [at] and nothing writes it later. */
private fun Method.requireSettled(at: Int, register: Int, what: String) {
    val body = controlBody()
    val from = ControlFlow.of(this).writesReaching(at, register)
    controlShape(from.size == 2 && from.all { it >= 0 && body[it].opcode in SETTLES }, "$what is settled another way")
    controlShape((at until body.size).none { body[it].writes(register) }, "$what is settled again later")
}

private val SETTLES = setOf(Opcode.MOVE, Opcode.CONST_4)
private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
