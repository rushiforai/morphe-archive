/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blur

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val SLOWER_PHONE = "$EXTENSION_PACKAGE/misc/SlowerPhone;"
internal const val REFRESH_RATE = "$EXTENSION_PACKAGE/misc/RefreshRate;"
internal const val PERFORMANCE_CLASS = "$SHARED_CONFIG->getDevicePerformanceClass()I"
internal const val ANDROID_UTILITIES = "Lorg/telegram/messenger/AndroidUtilities;"
internal const val MAX_REFRESH_RATE = "$ANDROID_UTILITIES->screenMaxRefreshRate:F"
internal const val PREFERRED_REFRESH_RATE = "Landroid/view/WindowManager\$LayoutParams;->preferredRefreshRate:F"
private const val SET_MAX_REFRESH_RATE = "setPreferredMaxRefreshRate"

/** Telegram's speed rating, answered by the extension first when the slower-phone switch is on. */
internal class SlowerPhonePlan(val method: MutableMethod?, val missing: String?) {
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        val target = into(method!!)
        target.addInstructionsWithLabels(0, """
            invoke-static {}, $SLOWER_PHONE->performanceClass()I
            move-result v0
            if-ltz v0, :hush_stock
            return v0
        """, ExternalLabel("hush_stock", target.getInstruction(0)))
    }

    fun rehearse() = apply { MutableMethod(ImmutableMethod.of(it)) }

    companion object {
        fun missing(why: String) = SlowerPhonePlan(null, why)
    }
}

/**
 * SharedConfig.getDevicePerformanceClass, which every speed check in Telegram asks, chat blur's
 * own rating included. It takes nothing and answers in an int, so its first register is free at
 * the start.
 */
internal fun BytecodePatchContext.resolveSlowerPhone(): SlowerPhonePlan {
    requireStatusMethod("slowerPhone")
    controlHook(SLOWER_PHONE, "performanceClass", listOf(), "I")
    val config = tgMutableClassDefByOrNull(SHARED_CONFIG) ?: return SlowerPhonePlan.missing("SharedConfig is missing")
    val rating = config.methods.filter { it.origString() == PERFORMANCE_CLASS && AccessFlags.STATIC.isSet(it.accessFlags) }
    if (rating.size != 1) return SlowerPhonePlan.missing("Telegram's speed rating changed (${rating.size} found)")
    val method = rating.single()
    if (method.controlBody().isEmpty() || method.implementation!!.registerCount < 1) {
        return SlowerPhonePlan.missing("Telegram's speed rating has no register to answer in")
    }
    return SlowerPhonePlan(method, null)
}

/** Every read of the screen's top rate on its way into a window's preferred rate. */
internal class RefreshRatePlan(val sites: List<Pair<MutableMethod, Int>>, val missing: String?) {
    /** Each read goes past the extension right after it, from the bottom up so each index still holds. */
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        for ((method, reads) in sites.groupBy({ it.first }, { it.second })) {
            val target = into(method)
            for (at in reads.sortedDescending()) {
                val rate = target.getInstruction(at).namedRegisters().single()
                target.addInstructions(at + 1, """
                    invoke-static/range {v$rate .. v$rate}, $REFRESH_RATE->rate(F)F
                    move-result v$rate
                """)
            }
        }
    }

    fun rehearse() {
        val copies = HashMap<MutableMethod, MutableMethod>()
        apply { copies.getOrPut(it) { MutableMethod(ImmutableMethod.of(it)) } }
    }

    companion object {
        fun missing(why: String) = RefreshRatePlan(emptyList(), why)
    }
}

/**
 * AndroidUtilities.setPreferredMaxRefreshRate, for a window and for a popup's layout, and any other
 * code that puts the screen's top rate into a window's preferred rate (a Dialog's onCreate in
 * 13.4.6). Each `sget screenMaxRefreshRate` in them is capped right after it, so Telegram's own
 * reading stays whole for the speed rating. Both setPreferredMaxRefreshRate methods must read it,
 * and nothing may land right after a read.
 */
internal fun BytecodePatchContext.resolveRefreshRate(): RefreshRatePlan {
    requireStatusMethod("limit60Hz")
    controlHook(REFRESH_RATE, "rate", listOf("F"), "F")
    val sites = mutableListOf<Pair<MutableMethod, Int>>()
    forEachClassMentioning(Mention.reference(MAX_REFRESH_RATE) and Mention.reference(PREFERRED_REFRESH_RATE)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (method in tgMutableClassDefBy(cls.type).methods) {
            val body = method.controlBody()
            if (body.none { it.opcode == Opcode.IPUT && it.controlRef() == PREFERRED_REFRESH_RATE }) continue
            body.indices.filter { body[it].opcode == Opcode.SGET && body[it].controlRef() == MAX_REFRESH_RATE }
                .forEach { sites += method to it }
        }
    }
    val setters = sites.map { it.first }.distinct().filter { it.origName == SET_MAX_REFRESH_RATE }
    if (setters.size != 2) return RefreshRatePlan.missing("Telegram's refresh rate setters changed (${setters.size} read the top rate)")
    for ((method, read) in sites) {
        val body = method.controlBody()
        if (read + 1 >= body.size) return RefreshRatePlan.missing("a refresh rate read ends its method")
        val flow = ControlFlow.of(method)
        val into = read + 1
        if (flow.normal.indices.any { from -> from != read && into in flow.normal[from] } || flow.exceptional.any { into in it }) {
            return RefreshRatePlan.missing("Telegram's refresh rate code jumps in right after a read")
        }
    }
    return RefreshRatePlan(sites, null)
}
