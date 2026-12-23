/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.stickers

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val CACHE_LIMIT = "$EXTENSION_PACKAGE/misc/CacheLimit;"
internal const val CACHE_CODE = "$CACHE_LIMIT->cleanupCode(I)I"
internal const val CACHE_BYTES = "$CACHE_LIMIT->cleanupBytes(J)J"
internal const val CACHE_LABELS = "$CACHE_LIMIT->sliderLabels(Ljava/lang/Object;[Ljava/lang/String;)[Ljava/lang/String;"
internal const val CACHE_INDEX = "$CACHE_LIMIT->sliderIndex(Ljava/lang/Object;I)I"
internal const val CACHE_PICKED = "$CACHE_LIMIT->sliderPicked(Ljava/lang/Object;I)Z"

/** Telegram's key for its cache size code in SharedConfig's preferences. */
internal const val CACHE_KEY = "cache_limit"
internal const val PREFS_GET_INT = "Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I"
internal const val EDITOR_PUT_INT =
    "Landroid/content/SharedPreferences\$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences\$Editor;"
internal const val LIST_INDEX_OF = "Ljava/util/ArrayList;->indexOf(Ljava/lang/Object;)I"

/** 300 MB in bytes, what Telegram's cleanup holds the cache to for its code 1. */
internal const val STOCK_300_MB = 314572800L

/** SlideChooseView.setOptions(selected, drawables, names), by its parameters, which R8 leaves alone. */
internal val SLIDER_OPTIONS = listOf("I", "[Landroid/graphics/drawable/Drawable;", "[Ljava/lang/String;")

/** How far past its read of the code the cleanup may load the 300 MB. */
private const val CODE_TO_300_MB = 12

private const val OBJECT = "Ljava/lang/Object;"
private const val STRINGS = "[Ljava/lang/String;"

private class CacheRefused(why: String) : Exception(why)

private fun refuseCache(why: String): Nothing = throw CacheRefused(why)

/** One edit at instruction [at] of [method]; [put] makes it in the method it's handed, the real one or a copy. */
internal class CacheEdit(val method: MutableMethod, val at: Int, val put: (MutableMethod) -> Unit)

/**
 * Cache size limit's hooks: where the cleanup reads Telegram's code and where it loads 300 MB,
 * where Storage Usage hands its slider the sizes, and where the slider's callback saves a pick. Or
 * [missing], why this build's cache can't take another limit.
 */
internal class CacheLimitPlan(val edits: List<CacheEdit>, val missing: String?) {
    /** The same edits on copies, so a smali problem refuses before the app is touched. */
    fun rehearse() {
        edits.groupBy { it.method }.forEach { (method, own) -> edit(MutableMethod(ImmutableMethod.of(method)), own) }
    }

    fun apply() {
        edits.groupBy { it.method }.forEach { (method, own) -> edit(method, own) }
    }

    /** Last first, so the earlier indices still name the instructions they were read from. */
    private fun edit(target: MutableMethod, own: List<CacheEdit>) {
        own.sortedByDescending { it.at }.forEach { it.put(target) }
    }
}

/**
 * Telegram keeps the cache's size limit as a code under "cache_limit" in SharedConfig's preferences:
 * 1 for 300 MB, Integer.MAX_VALUE for none, and any other number that many of its gigabytes. Three
 * places read or write it. AutoDeleteMediaTask's cleanup reads it, skips on no limit, loads 300 MB
 * for 1 and works the rest out, then deletes old files while the cache is bigger. The runtime
 * answers the code it read, and the 300 MB, so the cleanup holds the cache to a size picked in
 * HushTelegram. Storage Usage builds its slider's list of codes from the phone's storage, names
 * them, hands the list to the slider's callback and the names to the slider; the runtime answers
 * the names and the stop shown, changing the list in place to its own sizes while one is picked.
 * The callback saves the picked stop's code; the runtime is asked first and takes a pick of its
 * own sizes, so Telegram's code isn't written then.
 */
internal fun BytecodePatchContext.resolveCacheLimit(): CacheLimitPlan {
    try {
        requireStatusMethod("cacheSizeLimit")
        controlHook(CACHE_LIMIT, "cleanupCode", listOf("I"), "I")
        controlHook(CACHE_LIMIT, "cleanupBytes", listOf("J"), "J")
        controlHook(CACHE_LIMIT, "sliderLabels", listOf(OBJECT, STRINGS), STRINGS)
        controlHook(CACHE_LIMIT, "sliderIndex", listOf(OBJECT, "I"), "I")
        controlHook(CACHE_LIMIT, "sliderPicked", listOf(OBJECT, "I"), "Z")
    } catch (changed: PatchException) {
        return CacheLimitPlan(emptyList(), "the cache size limit's runtime hooks changed (${changed.message})")
    }
    return try {
        CacheLimitPlan(cacheEdits(), null)
    } catch (refused: CacheRefused) {
        CacheLimitPlan(emptyList(), refused.message)
    } catch (refused: PatchException) {
        CacheLimitPlan(emptyList(), refused.message)
    } catch (refused: IllegalArgumentException) {
        CacheLimitPlan(emptyList(), "a cache size method can't be read (${refused.message})")
    }
}

private fun BytecodePatchContext.cacheEdits(): List<CacheEdit> {
    val users = mutableListOf<Pair<String, String>>()
    forEachClassMentioning(Mention.string(CACHE_KEY)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        cls.methods.filter { m -> m.controlBody().any { it.controlString() == CACHE_KEY } }.forEach { users += cls.type to it.toString() }
    }
    val methods = users.map { (type, method) -> tgMutableClassDefBy(type).methods.single { it.toString() == method } }
    val cleanups = methods.filter { m -> m.controlBody().any { it.wideLiteral() == STOCK_300_MB } }
    val sliders = methods.filter { m -> m.controlBody().any { it.isSliderOptions() } }
    // The cleanup saves a time of its own with putInt too, so only a save under "cache_limit" counts.
    val callbacks = methods.filter { m -> savesCode(m) }
    if (cleanups.size != 1) refuseCache("Telegram's cache cleanup no longer holds the cache to 300 MB in one place (${cleanups.size})")
    if (sliders.size != 1) refuseCache("Storage Usage no longer hands one cache slider its sizes (${sliders.size})")
    if (callbacks.size != 1) refuseCache("the cache slider no longer saves its pick in one place (${callbacks.size})")
    val cleanup = cleanups.single()
    val slider = sliders.single()
    val callback = callbacks.single()
    if (setOf(cleanup, slider, callback).size != 3) refuseCache("the cache cleanup, slider and callback are no longer three methods")
    return cleanupEdits(cleanup) + sliderEdits(slider, callback) + callbackEdits(callback, slider)
}

/** The cleanup's read of the code: the code the runtime answers, then its 300 MB. */
private fun cleanupEdits(cleanup: MutableMethod): List<CacheEdit> {
    val body = cleanup.controlBody()
    val read = codeRead(cleanup, "the cache cleanup")
    val code = (body[read + 1] as OneRegisterInstruction).registerA
    val smalls = body.indices.filter { body[it].wideLiteral() == STOCK_300_MB }
    if (smalls.size != 1) refuseCache("the cache cleanup loads 300 MB ${smalls.size} times")
    val small = smalls.single()
    if (small <= read + 1 || small - read > CODE_TO_300_MB) refuseCache("the cache cleanup no longer loads 300 MB right after it reads its code")
    if (body[small].opcode !in WIDE_CONSTS) refuseCache("the cache cleanup's 300 MB isn't a constant load")
    val bytes = (body[small] as OneRegisterInstruction).registerA
    if (small + 1 >= body.size) refuseCache("the cache cleanup ends at its 300 MB")
    val flow = ControlFlow.of(cleanup)
    requireNoLanding(flow, read + 2, "the cache cleanup's check of its code")
    requireNoLanding(flow, small + 1, "the instruction after the cache cleanup's 300 MB")
    return listOf(
        CacheEdit(cleanup, read + 2) { target ->
            target.addInstructions(read + 2, """
                invoke-static/range {v$code .. v$code}, $CACHE_CODE
                move-result v$code
            """)
        },
        CacheEdit(cleanup, small + 1) { target ->
            target.addInstructions(small + 1, """
                invoke-static/range {v$bytes .. v${bytes + 1}}, $CACHE_BYTES
                move-result-wide v$bytes
            """)
        },
    )
}

/**
 * The slider's setOptions, after Storage Usage looked its code up in the list it handed the
 * callback: the runtime answers the names and the stop shown, from that list.
 */
private fun sliderEdits(slider: MutableMethod, callback: Method): List<CacheEdit> {
    val body = slider.controlBody()
    val read = codeRead(slider, "Storage Usage's cache slider")
    val options = (read + 2 until body.size).firstOrNull { body[it].isSliderOptions() }
        ?: refuseCache("Storage Usage no longer hands its cache slider the sizes after reading the code")
    val lookups = (read + 2 until options).filter { body[it].controlRef() == LIST_INDEX_OF }
    if (lookups.size != 1) refuseCache("Storage Usage looks its cache code up ${lookups.size} times before the slider gets it")
    val lookup = lookups.single()
    val list = body[lookup].namedRegisters()[0]
    val handed = slider.controlBody().indices.filter { at ->
        val call = body[at]
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference
        at < options && call.opcode in DIRECT_CALLS && target?.name == "<init>" && target.definingClass == callback.definingClass &&
            call.namedRegisters().getOrNull(1) == list
    }
    if (handed.size != 1) refuseCache("Storage Usage no longer hands the cache slider's callback the list it shows (${handed.size})")
    val operands = body[options].namedRegisters()
    if (operands.size != 4) refuseCache("the cache slider's setOptions takes ${operands.size} registers")
    val index = operands[1]
    val labels = operands[3]
    if (list > 15 || index > 15 || labels > 15) refuseCache("the cache slider's registers can't be passed to the extension as they are")
    if (list == index || list == labels || index == labels) refuseCache("the cache slider's list, stop and names share a register")
    val from = minOf(handed.single(), lookup)
    if ((from + 1 until options).any { writes(body[it], list) || writes(body[it], labels) }) {
        refuseCache("Storage Usage changes the cache slider's list or names before the slider gets them")
    }
    return listOf(CacheEdit(slider, options) { target ->
        target.addInstructionsAtControlFlowLabel(options, """
            invoke-static {v$list, v$labels}, $CACHE_LABELS
            move-result-object v$labels
            invoke-static {v$list, v$index}, $CACHE_INDEX
            move-result v$index
        """)
    })
}

/**
 * The callback's start, before it reads the list it was made with and saves the picked code: the
 * runtime gets the list and the stop, and a yes skips the save.
 */
private fun BytecodePatchContext.callbackEdits(callback: MutableMethod, slider: Method): List<CacheEdit> {
    if (AccessFlags.STATIC.isSet(callback.accessFlags) || callback.origParameterTypes != listOf("I") || callback.origReturnType != "V") {
        refuseCache("the cache slider's callback is no longer an instance method taking the stop")
    }
    val body = callback.controlBody()
    if (body.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }) {
        refuseCache("the cache slider's callback is shared with other code")
    }
    val reads = body.indices.filter { body[it].opcode == Opcode.IGET_OBJECT && body[it].controlField()?.definingClass == callback.definingClass }
    if (reads.size != 1) refuseCache("the cache slider's callback reads ${reads.size} fields of its own")
    val field = body[reads.single()].controlField()!!
    // The constructor the slider calls keeps its first argument, the list, in that field.
    val made = slider.controlBody().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.name == "<init>" && it.definingClass == callback.definingClass }.map { it.toString() }.toSet()
    val constructors = tgMutableClassDefBy(callback.definingClass).methods.filter { it.name == "<init>" && it.toString() in made }
    if (constructors.size != 1) refuseCache("the cache slider's callback is made ${constructors.size} ways")
    val constructor = constructors.single()
    val first = constructor.localRegisterCount() + 1
    val kept = constructor.controlBody().any { put ->
        put.opcode == Opcode.IPUT_OBJECT && put.controlField()?.toString() == field.toString() && put.namedRegisters()[0] == first
    }
    if (!kept) refuseCache("the cache slider's callback no longer keeps the list it's made with")
    if (callback.localRegisterCount() < 1) refuseCache("the cache slider's callback has no local to answer in")
    val self = callback.localRegisterCount()
    val stop = self + 1
    if (self > 15 || stop > 15) refuseCache("the cache slider's callback's registers can't be passed to the extension as they are")
    if (ControlFlow.of(callback).normal.any { 0 in it }) refuseCache("something jumps back to the start of the cache slider's callback")
    return listOf(CacheEdit(callback, 0) { target ->
        target.addInstructionsWithLabels(0, """
            iget-object v0, v$self, $field
            invoke-static {v0, v$stop}, $CACHE_PICKED
            move-result v0
            if-eqz v0, :hush_stock
            return-void
        """, ExternalLabel("hush_stock", target.getInstruction(0)))
    })
}

/**
 * The one read of "cache_limit" in [method]: the key's load, SharedPreferences.getInt a few
 * instructions on with that key, and its move-result. The index of the getInt.
 */
private fun codeRead(method: Method, what: String): Int {
    val body = method.controlBody()
    val reads = body.indices.filter { body[it].controlString() == CACHE_KEY }.mapNotNull { load ->
        val key = (body[load] as OneRegisterInstruction).registerA
        val call = (load + 1 until minOf(body.size, load + 4)).firstOrNull { body[it].controlRef() == PREFS_GET_INT }
            ?: return@mapNotNull null
        if (body[call].namedRegisters().getOrNull(1) != key || (load + 1 until call).any { writes(body[it], key) }) return@mapNotNull null
        call
    }
    if (reads.size != 1) refuseCache("$what reads its cache code ${reads.size} times")
    val call = reads.single()
    if (body.getOrNull(call + 1)?.opcode != Opcode.MOVE_RESULT) refuseCache("$what no longer keeps the cache code it reads")
    if (call + 2 >= body.size) refuseCache("$what ends at its cache code")
    return call
}

/** Whether [method] saves a code under "cache_limit": the key's load, then Editor.putInt a few instructions on with that key. */
private fun savesCode(method: Method): Boolean {
    val body = method.controlBody()
    return body.indices.filter { body[it].controlString() == CACHE_KEY }.any { load ->
        val key = (body[load] as OneRegisterInstruction).registerA
        val call = (load + 1 until minOf(body.size, load + 4)).firstOrNull { body[it].controlRef() == EDITOR_PUT_INT }
            ?: return@any false
        body[call].namedRegisters().getOrNull(1) == key && (load + 1 until call).none { writes(body[it], key) }
    }
}

/** Throws unless only the instruction before [at] leads to it: code going in front of it runs for no other path. */
private fun requireNoLanding(flow: ControlFlow, at: Int, what: String) {
    if (flow.normal.indices.any { from -> from != at - 1 && at in flow.normal[from] }) refuseCache("something jumps to $what")
    if (flow.exceptional.any { at in it }) refuseCache("$what is where a throw lands")
}

/** Whether [instruction] writes [register], alone or as the second half of a wide pair. */
private fun writes(instruction: Instruction, register: Int): Boolean {
    val first = (instruction as? OneRegisterInstruction)?.registerA ?: return false
    return instruction.opcode.setsRegister() && first == register ||
        instruction.opcode.setsWideRegister() && first == register - 1
}

private fun Instruction.wideLiteral(): Long? = if (opcode in WIDE_CONSTS) (this as WideLiteralInstruction).wideLiteral else null

private fun Instruction.isSliderOptions(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val target = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return target.returnType == "V" && target.parameterTypes.map(CharSequence::toString) == SLIDER_OPTIONS
}

private val WIDE_CONSTS = setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE)
private val DIRECT_CALLS = setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)
