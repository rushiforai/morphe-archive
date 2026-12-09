/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val VIDEO_SEEK = "$EXTENSION_PACKAGE/misc/VideoSeek;"
internal const val SEEK_MILLIS_HOOK = "$VIDEO_SEEK->seekMillis(J)J"
internal const val SEEK_STEP_HOOK = "$VIDEO_SEEK->seekStep(I)I"
internal const val SEEK_FLOOR_HOOK = "$VIDEO_SEEK->seekFloor(J)J"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"
/** The plural key Telegram formats its skip hint with, "10 seconds". */
private const val SKIP_HINT = "Seconds"
private const val STOCK_SKIP = 10_000L
private const val STOCK_FLOOR = -9_000L
/** A video shorter than this has no double tap skip at all, which stays Telegram's. */
private const val SHORTEST_SKIPPABLE = 15_000L
private val WIDE_LOADS = setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE)
private val INT_LOADS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

/**
 * Where the two video players load the numbers of a double tap skip, and the hook each one goes
 * through. [missing] is why this build can't have the switch.
 */
internal class VideoSeekHooks(val edits: List<Edit>, val missing: String?) {
    /**
     * In [signature] of [type], the hook goes in at [at] and hands [register] to [hook], which
     * answers in the same register: a long after a 10 second or 9 second load, the int skip where
     * the floating player's two directions meet.
     */
    class Edit(val type: String, val signature: String, val at: Int, val register: Int, val hook: String, val wide: Boolean) {
        val code get() = if (wide) "invoke-static/range {v$register .. v${register + 1}}, $hook\nmove-result-wide v$register"
            else "invoke-static/range {v$register .. v$register}, $hook\nmove-result v$register"
    }

    /** The same edits on copies, so a smali problem refuses before the app is touched. */
    fun rehearse(context: BytecodePatchContext) {
        for ((method, sites) in grouped(context)) insert(MutableMethod(ImmutableMethod.of(method)), sites)
    }

    fun apply(context: BytecodePatchContext) {
        for ((method, sites) in grouped(context)) insert(method, sites)
    }

    private fun grouped(context: BytecodePatchContext) = edits.groupBy { it.type to it.signature }.map { (key, sites) ->
        context.tgMutableClassDefBy(key.first).methods.single { it.toString() == key.second } to sites
    }

    /** From the bottom up, so each index still names Telegram's instruction; a branch onto one runs the hook too. */
    private fun insert(target: MutableMethod, sites: List<Edit>) {
        for (site in sites.sortedByDescending { it.at }) target.addInstructionsAtControlFlowLabel(site.at, site.code)
    }
}

/**
 * Telegram skips 10 seconds on a double tap at either side of a playing video, in two players.
 *
 * The full screen viewer first asks a check of its own whether the tap can skip: the video has to
 * be over 15 seconds long and, going forward, more than 10 seconds from its end. Its gesture
 * handler then loads the 10 seconds once, for the skip and for the hint that counts the skipped
 * time, and drops a skip back that would land more than 9 seconds below zero.
 *
 * The floating picture in picture player loads the skip as an int, 10 seconds or minus 10 by
 * side, widens it where the two meet, drops the same skip back, and loads the 10 seconds again for
 * its hint. Both hints format the total with Telegram's "Seconds" plural.
 *
 * Every load becomes the load and a hook that passes any other number through unchanged.
 */
internal fun BytecodePatchContext.resolveVideoSeek(): VideoSeekHooks {
    controlHook(VIDEO_SEEK, "seekMillis", listOf("J"), "J")
    controlHook(VIDEO_SEEK, "seekStep", listOf("I"), "I")
    controlHook(VIDEO_SEEK, "seekFloor", listOf("J"), "J")
    requireStatusMethod("videoSeek")
    fun missing(why: String) = VideoSeekHooks(emptyList(), why)

    val viewer = tgMutableClassDefByOrNull(PHOTO_VIEWER) ?: return missing("the video viewer is missing")
    val checks = viewer.methods.filter { m ->
        m.origParameterTypes == listOf(MOTION_EVENT) && m.origReturnType == "Z" &&
            m.controlBody().let { body -> body.any { it.wideLoad(SHORTEST_SKIPPABLE) } && body.any { it.wideLoad(STOCK_SKIP) } }
    }
    if (checks.size != 1) return missing("the video viewer no longer checks in one place whether a double tap can skip (${checks.size})")
    val check = checks.single()
    val edits = mutableListOf<VideoSeekHooks.Edit>()
    edits += after(check, STOCK_SKIP, SEEK_MILLIS_HOOK)
        ?: return missing("the video viewer's double tap check no longer loads its 10 seconds once")

    val gestures = mutableListOf<Method>()
    val floating = mutableListOf<Method>()
    forEachClassMentioning(Mention.string(SKIP_HINT) and Mention.literal(STOCK_SKIP) and Mention.literal(STOCK_FLOOR)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (m in cls.methods) {
            val body = m.controlBody()
            if (body.none { it.controlString() == SKIP_HINT } || body.none { it.wideLoad(STOCK_FLOOR) }) continue
            val asks = body.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == check.toString() }
            if (asks) gestures += m
            else if (m.origName == "onDoubleTap" && m.origParameterTypes == listOf(MOTION_EVENT) && m.origReturnType == "Z") floating += m
        }
    }
    if (gestures.size != 1) return missing("the video viewer no longer skips on a double tap in one place (${gestures.size})")
    if (floating.size != 1) return missing("the floating player no longer skips on a double tap in one place (${floating.size})")

    val gesture = gestures.single()
    edits += after(gesture, STOCK_SKIP, SEEK_MILLIS_HOOK) ?: return missing("the video viewer no longer loads its 10 second skip once")
    edits += after(gesture, STOCK_FLOOR, SEEK_FLOOR_HOOK) ?: return missing("the video viewer no longer drops a skip back from the start once")

    val player = floating.single()
    edits += merge(player) ?: return missing("the floating player no longer picks 10 seconds either way in one place")
    edits += after(player, STOCK_FLOOR, SEEK_FLOOR_HOOK) ?: return missing("the floating player no longer drops a skip back from the start once")
    edits += after(player, STOCK_SKIP, SEEK_MILLIS_HOOK) ?: return missing("the floating player's hint no longer loads its 10 seconds once")
    return VideoSeekHooks(edits, null)
}

private fun Instruction.wideLoad(value: Long) = opcode in WIDE_LOADS && (this as WideLiteralInstruction).wideLiteral == value
private fun Instruction.intLoad(value: Long) = opcode in INT_LOADS && (this as WideLiteralInstruction).wideLiteral == value

/** Every index a branch, a switch arm or a handler lands on, other than by falling through. */
private fun Method.landings(): Set<Int> {
    val flow = ControlFlow.of(this)
    val found = mutableSetOf<Int>()
    flow.normal.forEachIndexed { from, next -> next.filter { it != from + 1 }.forEach { found += it } }
    flow.exceptional.forEach { found += it }
    return found
}

/** The one wide load of [value] in [method], with the hook right after it where nothing else lands. */
private fun after(method: Method, value: Long, hook: String): VideoSeekHooks.Edit? {
    val body = method.controlBody()
    val at = body.indices.filter { body[it].wideLoad(value) }.singleOrNull() ?: return null
    if (at + 1 >= body.size || at + 1 in method.landings()) return null
    val register = (body[at] as OneRegisterInstruction).registerA
    return VideoSeekHooks.Edit(method.definingClass, method.toString(), at + 1, register, hook, wide = true)
}

/**
 * The floating player's skip: 10 seconds into one register on one side and minus 10 on the
 * other, the first jumping past the second to where the int is widened. The hook goes in there,
 * so both sides pass through it.
 */
private fun merge(method: Method): VideoSeekHooks.Edit? {
    val body = method.controlBody()
    val forward = body.indices.filter { body[it].intLoad(STOCK_SKIP) }.singleOrNull() ?: return null
    val back = body.indices.filter { body[it].intLoad(-STOCK_SKIP) }.singleOrNull() ?: return null
    val first = minOf(forward, back)
    val widen = first + 3
    if (maxOf(forward, back) != first + 2 || widen >= body.size) return null
    val register = (body[first] as OneRegisterInstruction).registerA
    if ((body[first + 2] as OneRegisterInstruction).registerA != register) return null
    if (body[widen].opcode != Opcode.INT_TO_LONG || body[widen].namedRegisters().getOrNull(1) != register) return null
    if (ControlFlow.of(method).normal[first + 1] != listOf(widen)) return null
    return VideoSeekHooks.Edit(method.definingClass, method.toString(), widen, register, SEEK_STEP_HOOK, wide = false)
}
