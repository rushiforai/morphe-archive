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
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.readsAfter
import app.morphe.util.names.loadsInt
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val VIEW_THREAD = "$EXTENSION_PACKAGE/misc/ViewThread;"
internal const val VIEW_THREAD_HOOK = "$VIEW_THREAD->linked(I)I"
internal const val VIEW_THREAD_ROOT_HOOK = "$VIEW_THREAD->threadId(Ljava/lang/Object;Ljava/lang/Object;I)I"
internal const val VIEW_THREAD_SCROLL_HOOK = "$VIEW_THREAD->scrollToId(Ljava/lang/Object;Ljava/lang/Object;I)I"
internal const val VIEW_THREAD_HAS_LINK = "Lorg/telegram/tgnet/TLRPC\$Chat;->has_link:Z"
private const val VIEW_THREAD_MEGAGROUP = "Lorg/telegram/tgnet/TLRPC\$Chat;->megagroup:Z"
internal const val VIEW_THREAD_LABEL = "Lorg/telegram/messenger/R\$string;->ViewThread:I"
private const val VIEW_THREAD_CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
private const val VIEW_THREAD_MESSAGE = "Lorg/telegram/messenger/MessageObject;"
private const val VIEW_THREAD_TL_MESSAGE = "Lorg/telegram/tgnet/TLRPC\$Message;"
private const val VIEW_THREAD_GET_DISCUSSION = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getDiscussionMessage;"

/** How far past the linked-channel read Telegram's View Thread label may load. */
private const val VIEW_THREAD_REACH = 40

/** How far ahead of the openDiscussionMessageChat call its message and chat loads may sit. */
private const val VIEW_THREAD_OPEN_REACH = 12

/** Verified open-thread call site inside ChatActivity's option handler. */
internal class ViewThreadOpenSite(
    val method: MutableMethod,
    val callIndex: Int,
    val thisReg: Int,
    val msgReg: Int,
    val nullMsg1Reg: Int,
    val msgIdReg: Int,
    val scrollReg: Int,
    val nullMsg2Reg: Int,
    val chatField: String,
    val messageOwnerField: String,
)

/**
 * View Thread on every reply (#161, #174): the message menu builder's linked-channel reads [sites],
 * plus the option handler's open-thread call [open], or why this build can't have them.
 */
internal class ViewThreadPlan(
    val missing: String?,
    private val builder: MutableMethod? = null,
    internal val sites: List<Int> = emptyList(),
    internal val open: ViewThreadOpenSite? = null,
) {
    fun apply() {
        insertViewThread(builder!!, sites)
        insertViewThreadOpen(open!!.method, open)
    }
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

private fun insertViewThreadOpen(method: MutableMethod, site: ViewThreadOpenSite) {
    method.addInstructionsAtControlFlowLabel(site.callIndex, """
        iget-object v${site.nullMsg1Reg}, v${site.thisReg}, ${site.chatField}
        iget-object v${site.nullMsg2Reg}, v${site.msgReg}, ${site.messageOwnerField}
        invoke-static {v${site.nullMsg1Reg}, v${site.nullMsg2Reg}, v${site.msgIdReg}}, $VIEW_THREAD_SCROLL_HOOK
        move-result v${site.scrollReg}
        invoke-static {v${site.nullMsg1Reg}, v${site.nullMsg2Reg}, v${site.msgIdReg}}, $VIEW_THREAD_ROOT_HOOK
        move-result v${site.msgIdReg}
        const/4 v${site.nullMsg1Reg}, 0x0
        const/4 v${site.nullMsg2Reg}, 0x0
    """)
}

/**
 * Telegram's builder offers its View Thread (View N replies on a message with replies) under one
 * gate, written out in each branch that can reach it: the open chat is a group, the message is
 * there, the group has a linked channel or the message has replies, the group is a supergroup and
 * the message belongs to a thread. Choosing it calls ChatActivity's discussion opener with the
 * tapped message's own ID and scrollToMsgId=0. In an ordinary supergroup without a linked channel,
 * Telegram's server rejects a child reply's ID, so we also hook that call to pass the thread root's
 * ID and scrollToMsgId=originalMsgId (#174).
 */
internal fun BytecodePatchContext.resolveViewThread(
    builder: MutableMethod,
    choose: MutableMethod,
    chat: String,
): ViewThreadPlan = try {
    requireStatusMethod("viewThread")
    controlHook(VIEW_THREAD, "linked", listOf("I"), "I")
    controlHook(VIEW_THREAD, "threadId", listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "I"), "I")
    controlHook(VIEW_THREAD, "scrollToId", listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "I"), "I")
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

    val open = resolveViewThreadOpen(choose, chat)

    // Assembled on copies first, so a refusal leaves the app untouched.
    insertViewThread(MutableMethod(ImmutableMethod.of(builder)), reads)
    insertViewThreadOpen(MutableMethod(ImmutableMethod.of(choose)), open)
    ViewThreadPlan(null, builder, reads, open)
} catch (refused: PatchException) {
    ViewThreadPlan(refused.message ?: "the message menu's View Thread can't be read")
} catch (failed: RuntimeException) {
    ViewThreadPlan("the message menu's View Thread doesn't compile (${failed.javaClass.simpleName}: ${failed.message})")
}

private fun BytecodePatchContext.resolveViewThreadOpen(choose: MutableMethod, chat: String): ViewThreadOpenSite {
    val chatClass = tgClassDefByOrNull(chat) ?: throw PatchException("the chat screen is gone")
    val messageClass = tgClassDefByOrNull(VIEW_THREAD_MESSAGE) ?: throw PatchException("MessageObject is gone")
    val ownerFields = messageClass.fields.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && AccessFlags.PUBLIC.isSet(it.accessFlags) && it.type == VIEW_THREAD_TL_MESSAGE
    }
    controlShape(ownerFields.size == 1, "MessageObject no longer exposes one TLRPC.Message field")
    val messageOwnerField = "${messageClass.type}->${ownerFields.single().name}:$VIEW_THREAD_TL_MESSAGE"

    val openers = chatClass.methods.filter { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) && method.origReturnType == "V" &&
            method.origParameterTypes == listOf("J", VIEW_THREAD_MESSAGE, "I", "J", "I", "I", VIEW_THREAD_MESSAGE) &&
            method.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == VIEW_THREAD_GET_DISCUSSION }
    }
    controlShape(openers.size == 1, "the chat screen no longer has one thread opener")
    val openerRef = openers.single().toString()

    val body = choose.controlBody()
    val calls = body.indices.filter {
        body[it].opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
            (body[it] as? ReferenceInstruction)?.reference?.toString() == openerRef
    }
    controlShape(calls.size == 1, "the message menu handler no longer opens a thread in one place")
    val callIndex = calls.single()
    val range = body[callIndex] as RegisterRangeInstruction
    controlShape(range.registerCount == 10, "the thread opener call changed argument count")

    val thisReg = range.startRegister
    val nullMsg1Reg = range.startRegister + 3
    val msgIdReg = range.startRegister + 4
    val scrollReg = range.startRegister + 8
    val nullMsg2Reg = range.startRegister + 9

    val flow = ControlFlow.of(choose)
    val into = Array(body.size) { mutableListOf<Int>() }
    for (i in body.indices) (flow.normal[i] + flow.exceptional[i]).forEach { into[it] += i }

    val windowStart = maxOf(0, callIndex - VIEW_THREAD_OPEN_REACH)
    val moveIndex = (callIndex - 1 downTo windowStart + 1).firstOrNull { at ->
        body[at].opcode == Opcode.MOVE_RESULT && (body[at] as OneRegisterInstruction).registerA == msgIdReg &&
            body[at - 1].opcode == Opcode.INVOKE_VIRTUAL &&
            ((body[at - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.definingClass == messageClass.type && ref.origName == "getId" &&
                    ref.parameterTypes.isEmpty() && ref.returnType == "I"
            } == true
    } ?: throw PatchException("the thread opener no longer reads the selected message's ID right before calling")
    val getIdIndex = moveIndex - 1
    val msgReg = body[getIdIndex].namedRegisters().singleOrNull()
        ?: throw PatchException("the thread opener's message register can't be read")

    // Verify straight-line flow from the chat/message load into the call and zero-initialized scratch slots.
    val chatIndex = (getIdIndex - 1 downTo windowStart).firstOrNull { at ->
        body[at].opcode == Opcode.IGET_OBJECT &&
            (body[at] as TwoRegisterInstruction).registerB == thisReg &&
            body[at].controlField()?.let { it.definingClass == chat && it.type == VIEW_THREAD_CHAT } == true
    } ?: throw PatchException("the thread opener no longer reads the chat from the chat screen")
    val chatFieldRef = body[chatIndex].controlField()!!
    val chatField = "${chatFieldRef.definingClass}->${chatFieldRef.name}:${chatFieldRef.type}"

    for (at in (chatIndex + 1)..callIndex) {
        controlShape(into[at] == listOf(at - 1), "control flow branches into the thread opener argument setup")
    }
    fun Instruction.writtenRegisters(): Set<Int> {
        if (!opcode.setsRegister()) return emptySet()
        val dst = namedRegisters().firstOrNull() ?: return emptySet()
        return if (opcode.setsWideRegister()) setOf(dst, dst + 1) else setOf(dst)
    }
    fun lastWriteIsZero(reg: Int): Boolean {
        val lastWrite = ((callIndex - 1) downTo (moveIndex + 1)).firstOrNull { reg in body[it].writtenRegisters() }
            ?: return false
        return body[lastWrite].opcode == Opcode.CONST_4 &&
            (body[lastWrite] as OneRegisterInstruction).registerA == reg &&
            (body[lastWrite] as NarrowLiteralInstruction).narrowLiteral == 0
    }
    controlShape(lastWriteIsZero(nullMsg1Reg) && lastWriteIsZero(nullMsg2Reg) && lastWriteIsZero(scrollReg),
        "the thread opener no longer passes null messages and zero scroll target")

    // Ensure registers used by our invoke-static and iget-object stay intact (including wide writes) and fit 4-bit encoding.
    val mustStayIntact = setOf(thisReg, msgReg, msgIdReg)
    for (at in (moveIndex + 1) until callIndex) {
        controlShape(body[at].writtenRegisters().none { it in mustStayIntact },
            "the thread opener overwrites a register needed to resolve the thread root")
    }
    controlShape(listOf(thisReg, msgReg, nullMsg1Reg, msgIdReg, scrollReg, nullMsg2Reg).all { it in 0..15 } &&
        setOf(thisReg, msgReg, nullMsg1Reg, msgIdReg, scrollReg, nullMsg2Reg).size == 6,
        "the thread opener registers don't fit the root-resolution hook")

    // Prove scrollReg/msgIdReg are dead after callIndex (scrollReg changes Dalvik type from Zero to Integer)
    // and no exception handler around callIndex reads any register the hook mutates.
    val liveness = RegisterLiveness.of(choose)
    controlShape(choose.readsAfter(callIndex, scrollReg).isEmpty() && choose.readsAfter(callIndex, msgIdReg).isEmpty(),
        "the thread opener's message ID or scroll register is still read after the call")
    val handlerLive = (flow.exceptional[callIndex] + flow.exceptional[callIndex - 1])
        .flatMap { liveness.liveInto(it) }.toSet()
    controlShape(setOf(nullMsg1Reg, nullMsg2Reg, scrollReg, msgIdReg).none { it in handlerLive },
        "an exception handler around the thread opener reads a register the hook mutates")

    return ViewThreadOpenSite(
        method = choose,
        callIndex = callIndex,
        thisReg = thisReg,
        msgReg = msgReg,
        nullMsg1Reg = nullMsg1Reg,
        msgIdReg = msgIdReg,
        scrollReg = scrollReg,
        nullMsg2Reg = nullMsg2Reg,
        chatField = chatField,
        messageOwnerField = messageOwnerField,
    )
}
