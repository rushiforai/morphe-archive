/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.numbers.isShortNumber
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.definitionReaches
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val FORWARD_COUNTS = "$EXTENSION_PACKAGE/misc/ForwardCounts;"
internal const val FC_VIEWS_HOOK = "$FORWARD_COUNTS->views(Ljava/lang/Object;Ljava/lang/String;)Ljava/lang/String;"
internal const val FC_VIEWS = "$FD_TL_MESSAGE->views:I"
internal const val FC_FORWARDS = "$FD_TL_MESSAGE->forwards:I"
internal const val FC_MESSAGE_OWNER = "$FD_MESSAGE->messageOwner:$FD_TL_MESSAGE"
private const val FC_STRING = "Ljava/lang/String;"

/**
 * Where a message cell keeps the view count it measures and draws: the `iput-object` at [at] stores
 * the text in [text], and [message] still holds the MessageObject the views were read from.
 */
internal class ForwardCountsPlan(
    val method: MutableMethod,
    val at: Int,
    val message: Int,
    val text: Int,
    private val stubs: List<Triple<String, Int, String>>,
) {
    fun applyTo(context: BytecodePatchContext) {
        write(context, true)
        insert(method)
    }

    /** Builds both stubs and puts the hook into a copy first, so one that doesn't fit stops nothing halfway. */
    fun rehearse(context: BytecodePatchContext) {
        write(context, false)
        insert(MutableMethod(ImmutableMethod.of(method)))
    }

    private fun write(context: BytecodePatchContext, install: Boolean) =
        stubs.forEach { (name, registers, code) -> context.writeStub(FORWARD_COUNTS, name, registers, code, install) }

    private fun insert(target: MutableMethod) = target.addInstructionsAtControlFlowLabel(at, """
        invoke-static {v$message, v$text}, $FC_VIEWS_HOOK
        move-result-object v$text
    """)
}

private class NoForwardCounts(why: String) : Exception(why)

private fun countsNeed(ok: Boolean, why: String) {
    if (!ok) throw NoForwardCounts(why)
}

/**
 * Forward counts put how many times a channel post was forwarded after its view count, from the
 * count Telegram keeps with the post and refreshes with its views. The message cell's time measurer
 * reads the views, writes them through LocaleController.formatShortNumber and keeps the text on the
 * cell, where it's measured for the bubble's width and drawn beside the eye. The hook goes on that
 * text just before it's kept, so the count is measured and drawn with it. A build where it can't be
 * found keeps the rest of the patch.
 *
 * @return the plan, and null; or null and why there's none
 */
internal fun BytecodePatchContext.resolveForwardCounts(): Pair<ForwardCountsPlan?, String?> = try {
    Pair(forwardCountsPlan().also { it.rehearse(this) }, null)
} catch (missing: NoForwardCounts) {
    Pair(null, missing.message)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

/** The view count's site in one method: the views read, its formatting and the text kept on the cell. */
private class ViewsSite(val read: Int, val formatted: Int, val stored: Int, val text: Int)

private fun viewsSite(method: Method): ViewsSite? {
    val body = method.controlBody()
    val read = body.indexOfFirst { it.opcode == Opcode.IGET && it.controlRef() == FC_VIEWS }
    if (read < 0) return null
    val formatted = (read + 1 until body.size).firstOrNull {
        body[it].opcode == Opcode.INVOKE_STATIC && body[it].call()?.isShortNumber() == true
    } ?: return null
    var text = body.getOrNull(formatted + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }?.namedRegisters()?.single() ?: return null
    var at = formatted + 2
    // Plus passes the text through String.valueOf before it's kept.
    while (body.getOrNull(at)?.let { it.opcode == Opcode.INVOKE_STATIC && it.call()?.returnType == FC_STRING && it.namedRegisters() == listOf(text) } == true &&
        body.getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
        text = body[at + 1].namedRegisters().single()
        at += 2
    }
    val store = body.getOrNull(at) ?: return null
    val field = store.controlField()
    if (store.opcode != Opcode.IPUT_OBJECT || field == null || field.type != FC_STRING || field.definingClass != method.definingClass ||
        store.namedRegisters().first() != text) return null
    return ViewsSite(read, formatted, at, text)
}

private fun BytecodePatchContext.forwardCountsPlan(): ForwardCountsPlan {
    requireStatusMethod("forwardCounts")
    controlHook(FORWARD_COUNTS, "views", listOf("Ljava/lang/Object;", FC_STRING), FC_STRING)
    controlHook(FORWARD_COUNTS, "forwards", listOf("Ljava/lang/Object;"), "I")
    controlHook(FORWARD_COUNTS, "shortCount", listOf("I"), FC_STRING)
    controlMembers(FD_MESSAGE, "messageOwner:$FD_TL_MESSAGE")
    controlMembers(FD_TL_MESSAGE, "views:I", "forwards:I")

    // The time measurer: one message in, nothing out, the views read and written as a short number.
    val found = classDefsMentioning(Mention.reference(FC_VIEWS))
        .filter { !it.type.startsWith("Lapp/hushtelegram/") }
        .flatMap { owner -> owner.methods.filter { method ->
            method.origParameterTypes == listOf(FD_MESSAGE) && method.origReturnType == "V" &&
                !AccessFlags.STATIC.isSet(method.accessFlags) && viewsSite(method) != null
        } }
    countsNeed(found.size == 1, "the message cell's view count is missing or ambiguous")
    val measurer = found.single()
    val site = viewsSite(measurer)!!
    val flow = ControlFlow.of(measurer)
    val body = flow.instructions
    // The views are read off the message the method has in hand, and that register still holds it where the text is kept.
    val owners = flow.writesReaching(site.read, body[site.read].namedRegisters()[1])
    countsNeed(owners.size == 1 && owners.single() >= 0, "the view count is read from more than one message")
    val loaded = owners.single()
    countsNeed(body[loaded].opcode == Opcode.IGET_OBJECT && body[loaded].controlRef() == FC_MESSAGE_OWNER,
        "the view count no longer comes from the message")
    val message = body[loaded].namedRegisters()[1]
    countsNeed(message <= 15 && site.text <= 15, "the view count is kept out of a call's reach")
    countsNeed(flow.definitionReaches(loaded, site.stored, message), "the message isn't at hand where the view count is kept")

    // A count is written the way the views are: the same formatter, its count and its empty array in the same order.
    val format = body[site.formatted]
    val formatter = (format as ReferenceInstruction).reference.toString()
    val order = if (format.call()!!.parameterTypes.map { it.toString() } == listOf("[I", "I")) "{v0, p0}" else "{p0, v0}"
    val stubs = listOf(
        Triple("forwards", 2, """
            instance-of v0, p0, $FD_MESSAGE
            if-eqz v0, :hush_none
            check-cast p0, $FD_MESSAGE
            iget-object v0, p0, $FC_MESSAGE_OWNER
            if-eqz v0, :hush_none
            iget v0, v0, $FC_FORWARDS
            return v0
            :hush_none
            const/4 v0, 0x0
            return v0
        """),
        Triple("shortCount", 2, """
            const/4 v0, 0x0
            invoke-static $order, $formatter
            move-result-object v0
            return-object v0
        """),
    )
    return ForwardCountsPlan(
        method = tgMutableClassDefBy(measurer.definingClass).methods.single { it.toString() == measurer.toString() },
        at = site.stored,
        message = message,
        text = site.text,
        stubs = stubs,
    )
}
