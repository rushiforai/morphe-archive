/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.paste

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.patches.telegram.misc.localcontrols.controlSingle
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val LENGTH_COUNTER = "$EXTENSION_PACKAGE/misc/LengthCounter;"
internal const val LENGTH_COUNTER_SHOWN = "$LENGTH_COUNTER->shown(I)I"
internal const val LENGTH_COUNTER_CAPTION = "$LENGTH_COUNTER->caption(I)Ljava/lang/String;"
private const val COUNT_CHARACTERS = "Ljava/lang/Character;->codePointCount(Ljava/lang/CharSequence;II)I"
private const val ENTER_VIEW = "Lorg/telegram/ui/Components/ChatActivityEnterView;"

/** A text watcher that counts what's typed: [at] stores the count in [field] of the view in [holder]. */
private class Counted(val method: Method, val at: Int, val holder: Int, val field: String)

/** One edit to a watcher: the code put in front of [at], and where its jump goes. */
internal class LengthCounterSite(val method: MutableMethod, val at: Int, val code: String, val jump: Int?) {
    fun insert(target: MutableMethod = method) {
        if (jump == null) return target.addInstructionsAtControlFlowLabel(at, code)
        target.addInstructionsAtControlFlowLabel(at, code, ExternalLabel("hush_show", target.getInstruction(jump)))
    }
}

/**
 * The four watchers that count a message or a caption, each asked right where it would leave its
 * counter hidden: the message box, the attach menu's two captions ([attachMenu]) and the caption of
 * the photo viewer and stories ([captionView]). Whatever Telegram shows by itself stays its own.
 */
internal fun BytecodePatchContext.resolveLengthCounter(attachMenu: String, captionView: String): List<LengthCounterSite> {
    controlHook(LENGTH_COUNTER, "shown", listOf("I"), "I")
    controlHook(LENGTH_COUNTER, "caption", listOf("I"), "Ljava/lang/String;")
    val counted = classDefsMentioning(Mention.anyReference(listOf(COUNT_CHARACTERS))).flatMap { it.methods }
        .filter { it.origName == "afterTextChanged" }.flatMap { it.counts() }
    fun of(owner: String, count: Int, what: String) = counted.filter { it.field.startsWith("$owner->") }
        .also { controlShape(it.size == count, "$what is counted in ${it.size} places") }
    val sites = (of(ENTER_VIEW, 1, "the message box") + of(attachMenu, 2, "the attach menu's captions")).map { countdown(it) } +
        of(captionView, 1, "the photo viewer's caption").map { caption(it) }
    sites.forEach { it.insert(MutableMethod(ImmutableMethod.of(it.method))) }
    return sites
}

private fun Method.counts(): List<Counted> {
    val body = controlBody()
    return body.indices.filter { body[it].controlRef() == COUNT_CHARACTERS }.mapNotNull { call ->
        val store = body.getOrNull(call + 2)?.takeIf { it.opcode == Opcode.IPUT } ?: return@mapNotNull null
        val (value, holder) = store.namedRegisters()
        if (body[call + 1].opcode != Opcode.MOVE_RESULT || body[call + 1].namedRegisters().single() != value) return@mapNotNull null
        Counted(this, call + 2, holder, store.controlRef()!!)
    }
}

private fun BytecodePatchContext.own(counted: Counted) = tgMutableClassDefBy(counted.method.definingClass).methods
    .filter { it.toString() == counted.method.toString() }.controlSingle("a length counter's watcher")

/**
 * The message box and the attach menu: `left = limit - used`, hidden without a limit or while more
 * than a hundred are left, else shown from `left` on. Where it hides, the count goes in `left` and
 * the counter shows instead.
 */
private fun BytecodePatchContext.countdown(counted: Counted): LengthCounterSite {
    val method = own(counted)
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    fun target(index: Int) = flow.normal[index].filter { it != index + 1 }.controlSingle("a length counter's jump")
    fun after(from: Int, opcode: Opcode, vararg registers: Int) = (from + 1 until minOf(from + 12, body.size))
        .filter { body[it].opcode == opcode && body[it].namedRegisters() == registers.toList() }.controlSingle("a length counter's $opcode")
    val sub = (counted.at until minOf(counted.at + 20, body.size)).filter { body[it].opcode == Opcode.SUB_INT_2ADDR }
        .controlSingle("a length counter's characters left")
    val (left, used) = body[sub].namedRegisters()
    val far = after(sub, Opcode.IF_GT, left, used)
    val hide = target(far)
    // The attach menu asks the same of the count first, for its send button. Only the limit's own check hides.
    (counted.at until sub).filter { body[it].opcode == Opcode.IF_LEZ && body[it].namedRegisters() == listOf(left) && target(it) == hide }
        .controlSingle("a length counter's limit")
    val floor = (far + 1 until minOf(far + 4, body.size)).filter { body[it].opcode == Opcode.IF_GE && body[it].namedRegisters()[0] == left }
        .controlSingle("a length counter's lowest number")
    val lowest = body[floor].namedRegisters()[1]
    val show = target(floor)
    controlShape(hide > show && body[hide - 1].opcode in GOTOS, "a length counter hides somewhere else")
    controlShape((body[floor - 1] as? NarrowLiteralInstruction)?.narrowLiteral == -9999 && body[floor - 1].namedRegisters() == listOf(lowest) &&
        show == floor + 2 && body[floor + 1].opcode == Opcode.MOVE && body[floor + 1].namedRegisters() == listOf(left, lowest),
        "a length counter's lowest number changed")
    // The count's register is free here: one of the two ways in has already written a 100 over it.
    controlShape(left != used && listOf(left, used, counted.holder).all { it <= 15 } && counted.holder !in listOf(left, used) &&
        (counted.at until hide).none { it <= floor && body[it].opcode.setsRegister() && body[it].namedRegisters().first() == counted.holder },
        "a length counter's registers moved")
    return LengthCounterSite(method, hide, """
        iget v$used, v${counted.holder}, ${counted.field}
        invoke-static {v$used}, $LENGTH_COUNTER_SHOWN
        move-result v$used
        if-ltz v$used, :hush_hide
        move v$left, v$used
        goto :hush_show
        :hush_hide
        nop
    """.trimIndent(), show)
}

/** The photo viewer and stories: the counter has the number left within 25 of the limit, else no text. */
private fun BytecodePatchContext.caption(counted: Counted): LengthCounterSite {
    val method = own(counted)
    val body = method.controlBody()
    val flow = ControlFlow.of(method)
    val near = (counted.at until minOf(counted.at + 10, body.size)).filter { body[it].opcode == Opcode.IF_LE }
        .controlSingle("the caption counter's limit")
    val none = flow.normal[near].filter { it != near + 1 }.controlSingle("the caption counter without text")
    val text = body[none].namedRegisters().first()
    val load = (counted.at + 1 until near).filter { body[it].opcode == Opcode.IGET && body[it].controlRef() == counted.field }
        .controlSingle("the caption counter's count")
    controlShape(body[none].opcode == Opcode.MOVE_OBJECT && body[none - 1].opcode in GOTOS && flow.normal[none - 1] == listOf(none + 1) &&
        body[load].namedRegisters() == listOf(text, counted.holder) && text <= 15 &&
        (load + 1 until near).none { body[it].opcode.setsRegister() && body[it].namedRegisters().first() == text },
        "the caption counter without text changed")
    return LengthCounterSite(method, none, """
        invoke-static {v$text}, $LENGTH_COUNTER_CAPTION
        move-result-object v$text
        if-nez v$text, :hush_show
    """.trimIndent(), none + 1)
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
