/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.names.loadsInt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val VIEW_THREAD = "$EXTENSION_PACKAGE/misc/ViewThread;"
internal const val VIEW_THREAD_HOOK = "$VIEW_THREAD->linked(I)I"
internal const val VIEW_THREAD_HAS_LINK = "Lorg/telegram/tgnet/TLRPC\$Chat;->has_link:Z"
private const val VIEW_THREAD_MEGAGROUP = "Lorg/telegram/tgnet/TLRPC\$Chat;->megagroup:Z"
internal const val VIEW_THREAD_LABEL = "Lorg/telegram/messenger/R\$string;->ViewThread:I"

/** How far past the linked-channel read Telegram's View Thread label may load. */
private const val VIEW_THREAD_REACH = 40

/**
 * View Thread on every reply (#161): the message menu builder's linked-channel reads [sites],
 * each answered by the extension right after it, or why this build can't have them.
 */
internal class ViewThreadPlan(val missing: String?, private val builder: MutableMethod? = null, internal val sites: List<Int> = emptyList()) {
    fun apply() = insertViewThread(builder!!, sites)
}

private fun insertViewThread(method: MutableMethod, sites: List<Int>) {
    val body = method.implementation!!.instructions.toList()
    for (at in sites.sortedDescending()) {
        val register = (body[at] as OneRegisterInstruction).registerA
        method.addInstructionsAtControlFlowLabel(at + 1, """
            invoke-static/range {v$register .. v$register}, $VIEW_THREAD_HOOK
            move-result v$register
        """)
    }
}

/**
 * Telegram's builder offers its View Thread (View N replies on a message with replies) under one
 * gate, written out in each branch that can reach it: the open chat is a group, the message is
 * there, the group has a linked channel or the message has replies, the group is a supergroup and
 * the message belongs to a thread. Choosing it opens the thread by the message's own id, which the
 * server answers with the thread the message is in. So the only thing keeping a reply's thread out
 * of an ordinary group's menu is the linked-channel read: Telegram branches straight on to the
 * supergroup check when it's set, and only asks whether the message has replies when it isn't.
 * The hook sits between that read and its branch. Every branch's read, its branch, its supergroup
 * check and its View Thread label must be there, or nothing changes.
 */
internal fun BytecodePatchContext.resolveViewThread(builder: MutableMethod): ViewThreadPlan = try {
    requireStatusMethod("viewThread")
    controlHook(VIEW_THREAD, "linked", listOf("I"), "I")
    val body = builder.controlBody()
    val flow = ControlFlow.of(builder)
    val into = Array(body.size) { mutableListOf<Int>() }
    for (i in body.indices) (flow.normal[i] + flow.exceptional[i]).forEach { into[it] += i }
    val reads = body.indices.filter { body[it].opcode == Opcode.IGET_BOOLEAN && body[it].controlRef() == VIEW_THREAD_HAS_LINK }
    val labels = body.indices.filter { body[it].loadsInt() && body[it].controlRef() == VIEW_THREAD_LABEL }
    controlShape(reads.isNotEmpty() && reads.size == labels.size,
        "the message menu no longer offers View Thread behind a group's linked channel")
    for ((index, read) in reads.withIndex()) {
        val label = labels[index]
        controlShape(read < label && label - read <= VIEW_THREAD_REACH && (index + 1 == reads.size || label < reads[index + 1]),
            "View Thread is no longer offered right after the linked channel is read")
        val register = (body[read] as OneRegisterInstruction).registerA
        val branch = body[read + 1]
        controlShape(branch.opcode == Opcode.IF_NEZ && (branch as OneRegisterInstruction).registerA == register &&
            into[read + 1] == listOf(read),
            "the message menu no longer branches on the linked channel alone")
        val linked = flow.normal[read + 1].filter { it != read + 2 }
        controlShape(linked.size == 1 && (linked.single()..minOf(linked.single() + 2, body.size - 1)).any { body[it].controlRef() == VIEW_THREAD_MEGAGROUP } &&
            linked.single() in read + 2..label,
            "View Thread is no longer kept to supergroups")
    }
    // Assembled on a copy first, so a refusal leaves the app untouched.
    insertViewThread(MutableMethod(ImmutableMethod.of(builder)), reads)
    ViewThreadPlan(null, builder, reads)
} catch (refused: PatchException) {
    ViewThreadPlan(refused.message ?: "the message menu's View Thread can't be read")
} catch (failed: RuntimeException) {
    ViewThreadPlan("the message menu's View Thread doesn't compile (${failed.javaClass.simpleName}: ${failed.message})")
}
