/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.stickers

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.parameterRegister
import app.morphe.patches.telegram.misc.extension.parameterRegisterNumber
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.BitSet

internal const val RECENT_STICKERS = "$EXTENSION_PACKAGE/misc/RecentStickers;"
internal const val RECENT_KIND = "$RECENT_STICKERS->kind(I)V"
internal const val RECENT_SHOWN = "$RECENT_STICKERS->shown(I)I"
internal const val RECENT_KEPT = "$RECENT_STICKERS->kept(II)I"
internal const val RECENT_MEDIA_DATA = "Lorg/telegram/messenger/MediaDataController;"
internal const val RECENT_LIMIT = "Lorg/telegram/messenger/MessagesController;->maxRecentStickersCount:I"
internal const val RECENT_MIN = "Ljava/lang/Math;->min(II)I"
private const val RECENT_SUBLIST = "Ljava/util/ArrayList;->subList(II)Ljava/util/List;"

/** How many recent stickers the panel's Recently Used section shows as Telegram ships it. */
private const val RECENT_SHOWN_STOCK = 20

private val RECENT_COPIES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16)
private val RECENT_TYPE_READS = setOf(Opcode.IGET, Opcode.IGET_BYTE, Opcode.IGET_SHORT, Opcode.IGET_CHAR)

private class RecentRefused(why: String) : Exception(why)

private fun refuseRecent(why: String): Nothing = throw RecentRefused(why)

/**
 * Recent stickers to keep's hooks. MediaDataController hands the sticker panel its Recently Used
 * list from getRecentStickers, cut to the smaller of its size and 20; the runtime answers that 20
 * for the recent stickers list only. The list itself is trimmed to the server's limit
 * (maxRecentStickersCount) when a sticker is sent and when a loaded list is saved; the runtime
 * answers the larger of that limit and the pick there, for the same list only. Or [missing][StickerPanelPlan.missing],
 * why this build's recent stickers can't take another count.
 */
internal fun BytecodePatchContext.resolveRecentStickers(): StickerPanelPlan {
    try {
        requireStatusMethod("recentStickers")
        controlHook(RECENT_STICKERS, "kind", listOf("I"), "V")
        controlHook(RECENT_STICKERS, "shown", listOf("I"), "I")
        controlHook(RECENT_STICKERS, "kept", listOf("I", "I"), "I")
    } catch (changed: PatchException) {
        return StickerPanelPlan(emptyList(), "the recent stickers' runtime hooks changed (${changed.message})")
    }
    return try {
        StickerPanelPlan(recentEdits(), null)
    } catch (refused: RecentRefused) {
        StickerPanelPlan(emptyList(), refused.message)
    } catch (refused: PatchException) {
        StickerPanelPlan(emptyList(), refused.message)
    }
}

private fun BytecodePatchContext.recentEdits(): List<PanelEdit> {
    val controller = tgMutableClassDefByOrNull(RECENT_MEDIA_DATA) ?: refuseRecent("MediaDataController is gone")
    fun method(name: String, parameters: List<String>, result: String): MutableMethod =
        controller.methods.filter { it.origName == name && it.origParameterTypes == parameters && it.origReturnType == result }
            .singleOrNull() ?: refuseRecent("MediaDataController no longer has one $name")
    val edits = mutableListOf<PanelEdit>()

    // getRecentStickers(type, ...): R8 reuses the type's register before the cut, so the runtime
    // gets the type on the way in, then the 20 right before Math.min takes it. Plus Messenger's own
    // unlimited setting jumps straight to Math.min with its own count and keeps it.
    val getter = method("getRecentStickers", listOf("I", "Z"), "Ljava/util/ArrayList;")
    val body = getter.controlBody()
    val cuts = body.indices.filter { at ->
        val load = body[at]
        (load.opcode == Opcode.CONST_16 || load.opcode == Opcode.CONST) &&
            (load as NarrowLiteralInstruction).narrowLiteral == RECENT_SHOWN_STOCK &&
            body.getOrNull(at + 1)?.controlRef() == RECENT_MIN &&
            (load as OneRegisterInstruction).registerA in body[at + 1].namedRegisters() &&
            body.getOrNull(at + 2)?.opcode == Opcode.MOVE_RESULT &&
            body.subList(at + 2, minOf(body.size, at + 6)).any { it.controlRef() == RECENT_SUBLIST }
    }
    if (cuts.size != 1) refuseRecent("the recent stickers' list is no longer cut at 20 in one place (${cuts.size})")
    val cut = cuts.single()
    val count = (body[cut] as OneRegisterInstruction).registerA
    if (count > 15) refuseRecent("the recent stickers' cut can't be passed to the extension as it is")
    val flow = ControlFlow.of(getter)
    if (flow.normal.indices.any { 0 in flow.normal[it] || 0 in flow.exceptional[it] }) {
        refuseRecent("something jumps back to the start of the recent stickers' getter")
    }
    val type = getter.parameterRegister(0)
    edits += PanelEdit(getter, 0, "invoke-static/range {$type .. $type}, $RECENT_KIND")
    edits += PanelEdit(getter, cut + 1, """
        invoke-static {v$count}, $RECENT_SHOWN
        move-result v$count
    """)

    // addRecentSticker(type, ...): its first moves copy the type out of its parameter's register.
    val add = method("addRecentSticker", listOf("I", "Ljava/lang/Object;", "Lorg/telegram/tgnet/TLRPC\$Document;", "I", "Z"), "V")
    val addRead = limitRead(add, "a sent sticker")
    val parameter = add.parameterRegisterNumber(0)
    val addBody = add.controlBody()
    val copies = addBody.indices.filter { addBody[it].opcode in RECENT_COPIES && addBody[it].namedRegisters().getOrNull(1) == parameter }
    val addType = when (copies.size) {
        0 -> parameter.also { add.requireParameterIntact("Recent stickers to keep", 0, listOf(addRead)) }
        1 -> {
            add.requireParameterIntact("Recent stickers to keep", 0, copies)
            requireHeld(add, addBody[copies.single()].namedRegisters()[0], copies.single(), addRead, "a sent sticker")
        }
        else -> refuseRecent("a sent sticker's type is copied ${copies.size} times")
    }
    edits += keptEdit(add, addRead, addType, "a sent sticker")

    // processLoadedRecentDocuments saves a loaded list in a Runnable that holds the list's type and
    // trims the saved rows to the same limit.
    val load = method("processLoadedRecentDocuments", listOf("I", "Ljava/util/ArrayList;", "Z", "I", "Z"), "V")
    val made = load.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }
        .map { ((it as ReferenceInstruction).reference as TypeReference).type }.distinct()
    val saves = made.mapNotNull { tgMutableClassDefByOrNull(it) }.flatMap { cls ->
        cls.methods.filter { m ->
            m.name == "run" && m.parameterTypes.isEmpty() && m.returnType == "V" &&
                m.controlBody().any { it.opcode == Opcode.IGET && it.controlRef() == RECENT_LIMIT }
        }
    }
    if (saves.size != 1) refuseRecent("a loaded recent stickers list is no longer saved in one place (${saves.size})")
    val save = saves.single()
    val saveRead = limitRead(save, "a loaded list")
    val saveBody = save.controlBody()
    val types = saveBody.indices.filter { at ->
        val read = saveBody[at]
        val register = read.namedRegisters().firstOrNull()
        at < saveRead && read.opcode in RECENT_TYPE_READS && read.controlField()?.definingClass == save.definingClass &&
            saveBody.subList(at + 1, saveRead).any { (it.opcode == Opcode.IF_EQ || it.opcode == Opcode.IF_NE) && register in it.namedRegisters() }
    }
    if (types.size != 1) refuseRecent("a loaded list's save no longer tells its type in one place (${types.size})")
    val saveType = requireHeld(save, saveBody[types.single()].namedRegisters()[0], types.single(), saveRead, "a loaded list")
    edits += keptEdit(save, saveRead, saveType, "a loaded list")
    return edits
}

/** The one `iget` of maxRecentStickersCount in [method], which [what] trims its list to. */
private fun limitRead(method: Method, what: String): Int {
    val body = method.controlBody()
    val reads = body.indices.filter { body[it].opcode == Opcode.IGET && body[it].controlRef() == RECENT_LIMIT }
    if (reads.size != 1) refuseRecent("$what no longer reads the recent stickers limit once (${reads.size})")
    if (reads.single() + 1 >= body.size) refuseRecent("$what ends at its recent stickers limit")
    return reads.single()
}

/** Right after the limit is read: the runtime answers the limit for that list's type. */
private fun keptEdit(method: MutableMethod, read: Int, type: Int, what: String): PanelEdit {
    val limit = method.controlBody()[read].namedRegisters()[0]
    if (type > 15 || limit > 15 || type == limit) refuseRecent("$what's limit can't be passed to the extension as it is")
    return PanelEdit(method, read + 1, """
        invoke-static {v$type, v$limit}, $RECENT_KEPT
        move-result v$limit
    """)
}

/**
 * [register], once instruction [from] wrote it, still holding that at [readAt]: nothing gets there
 * from the method's start or from another write to it without passing [from]. A throw out of [from]
 * leaves the old value, so its handlers count as reached before it.
 */
private fun requireHeld(method: Method, register: Int, from: Int, readAt: Int, what: String): Int {
    val flow = ControlFlow.of(method)
    val reached = BitSet()
    val pending = ArrayDeque<Int>()
    fun visit(next: List<Int>) = next.forEach { if (!reached[it]) { reached.set(it); pending += it } }
    visit(listOf(0))
    flow.instructions.indices.filter { it != from && recentWrites(flow.instructions[it], register) }.forEach { visit(flow.normal[it]) }
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        if (at != from) visit(flow.normal[at])
        visit(flow.exceptional[at])
    }
    if (reached[readAt]) refuseRecent("$what's type isn't the one it trims at its recent stickers limit")
    return register
}

/** Whether [instruction] writes [register], alone or as the second half of a wide pair. */
private fun recentWrites(instruction: Instruction, register: Int): Boolean {
    val first = (instruction as? OneRegisterInstruction)?.registerA ?: return false
    return instruction.opcode.setsRegister() && first == register ||
        instruction.opcode.setsWideRegister() && first == register - 1
}
