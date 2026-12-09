/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.maintabs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireParameterIntact
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.loadsInt
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val PINNED_SEARCH = "$EXTENSION_PACKAGE/misc/PinnedSearch;"
internal const val PINNED_OFFSET = "$PINNED_SEARCH->offset(ILjava/lang/Object;F)F"
internal const val SEARCH_CHATS = "Lorg/telegram/messenger/R\$string;->SearchChats:I"

/** 48f as a float's bits: Telegram's dp(48), the search field's height on the chat list's top bar. */
private const val SEARCH_FIELD_HEIGHT = 0x42400000

private const val WHAT = "Keep the search field showing"

/**
 * Where Keep the search field showing goes in, or [missing], why this build can't have it.
 * [setter] is the chat list's one writer of its top bar's offset, and [limit] the chat list's own
 * method that answers how far the bar moves before the search field starts to go, called with
 * [limitCall]. [againMissing] is why the settings closing can't have the chat list move its bar
 * again, or null when it can: then the runtime's stub runs [setter] on the chat list it's handed.
 */
internal class SearchFieldPin(
    val setter: MutableMethod?,
    val limit: String?,
    val limitCall: Opcode?,
    val missing: String?,
    val againMissing: String? = missing,
) {
    /** The same edit on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse() {
        if (setter != null) insert(MutableMethod(ImmutableMethod.of(setter)))
    }

    fun apply() {
        if (setter != null) insert(setter)
    }

    /** The body of the runtime's stub that has a chat list move its top bar to an offset again. */
    fun againStub(): String? {
        if (setter == null || againMissing != null) return null
        return """
            check-cast p0, ${setter.definingClass}
            invoke-virtual {p0, p1}, ${setter.definingClass}->${setter.name}(F)V
            return-void
        """
    }

    /**
     * At the setter's first instruction, where nothing jumps: the chat list's own answer for how
     * far the bar moves without the search field goes to the runtime with the chat list and the
     * offset asked for, and the runtime's answer takes the offset's place for the whole method.
     */
    private fun insert(target: MutableMethod) {
        val self = target.localRegisterCount()
        val call = if (limitCall == Opcode.INVOKE_DIRECT) "invoke-direct/range" else "invoke-virtual/range"
        target.addInstructionsAtControlFlowLabel(0, """
            $call {v$self .. v$self}, $limit
            move-result v${self - 1}
            invoke-static/range {v${self - 1} .. v${self + 1}}, $PINNED_OFFSET
            move-result v${self + 1}
        """)
    }
}

/**
 * The chat list moves its whole top bar by one offset, 0 down to minus the bar's height, kept in a
 * float field of its own that one setter writes. The stories row takes the first part of that
 * height and the search field the rest, and the method that fades the search field works out how
 * far the bar has gone past the stories row: it calls the chat list's own `()I` answer for the
 * stories row's height, reads the offset, negates it and subtracts, then scales by dp(48) and sets
 * the search field's alpha. That method gives away all three: the offset's field, the stories
 * height and the search field, the one Telegram hints with its Search Chats words. The setter is
 * hooked at its start, so every way the bar moves (a scroll, a page change, the stories row coming
 * and going, Done after a selection) goes through the runtime, which can stop the offset at the
 * stories row's height.
 */
internal fun BytecodePatchContext.resolveSearchFieldPin(): SearchFieldPin {
    controlHook(PINNED_SEARCH, "offset", listOf("I", "Ljava/lang/Object;", "F"), "F")
    fun missing(why: String) = SearchFieldPin(null, null, null, why)

    // The search field: what the method setting the Search Chats hint reads off the chat list.
    val hinted = mutableMapOf<String, String>()
    forEachClassMentioning(Mention.reference(SEARCH_CHATS)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            val body = m.controlBody()
            if (body.none { it.loadsInt() && it.controlRef() == SEARCH_CHATS }) continue
            val self = m.localRegisterCount()
            for (read in body) {
                val field = read.controlField() ?: continue
                if (read.opcode == Opcode.IGET_OBJECT && read.namedRegisters()[1] == self && field.origDefiningClass == m.origDefiningClass) {
                    hinted[field.toString()] = cls.type
                }
            }
        }
    }
    if (hinted.isEmpty()) return missing("the chat list no longer hints its search field with Search Chats (0)")

    // The method fading the search field by how far the bar has gone past the stories row.
    data class Fade(val owner: String, val limit: Method, val limitCall: Opcode, val offset: String)
    val fades = mutableListOf<Fade>()
    for (owner in hinted.values.toSet()) {
        for (m in tgMutableClassDefBy(owner).methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.implementation == null) continue
            if (m.parameterTypes.isNotEmpty() || m.returnType != "V") continue
            val body = m.controlBody()
            val self = m.localRegisterCount()
            val faded = (0 until body.size - 1).filter { index ->
                val read = body[index]
                val alpha = body[index + 1]
                val call = alpha.call()
                read.opcode == Opcode.IGET_OBJECT && read.controlField()?.toString() in hinted && read.namedRegisters()[1] == self &&
                    alpha.opcode == Opcode.INVOKE_VIRTUAL && call?.origName == "setAlpha" &&
                    call.parameterTypes.map(CharSequence::toString) == listOf("F") && alpha.namedRegisters().first() == read.namedRegisters()[0]
            }
            val first = faded.firstOrNull() ?: continue
            for (index in 0 until first - 3) {
                val asked = body[index]
                val limit = asked.call() ?: continue
                val offset = body[index + 2]
                val field = offset.controlField() ?: continue
                val shape = asked.opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_DIRECT) && asked.namedRegisters() == listOf(self) &&
                    limit.origDefiningClass == m.origDefiningClass && limit.parameterTypes.isEmpty() && limit.returnType == "I" &&
                    body[index + 1].opcode == Opcode.MOVE_RESULT &&
                    offset.opcode == Opcode.IGET && field.type == "F" && field.origDefiningClass == m.origDefiningClass &&
                    offset.namedRegisters()[1] == self &&
                    body[index + 3].opcode == Opcode.NEG_FLOAT &&
                    body[index + 3].namedRegisters() == listOf(offset.namedRegisters()[0], offset.namedRegisters()[0]) &&
                    body.subList(index + 4, first).any { it.opcode == Opcode.CONST_HIGH16 && (it as NarrowLiteralInstruction).narrowLiteral == SEARCH_FIELD_HEIGHT }
                if (!shape) continue
                val own = tgMutableClassDefBy(owner).methods.singleOrNull { it.name == limit.name && it.parameterTypes.isEmpty() && it.returnType == "I" }
                    ?: continue
                fades += Fade(owner, own, asked.opcode, field.toString())
            }
        }
    }
    if (fades.size != 1) return missing("the chat list no longer fades its search field by its top bar's offset in one place (${fades.size})")
    val fade = fades.single()

    // The offset is the chat list's own, but any class could write it: the whole app is asked.
    val writes = mutableListOf<Pair<String, Method>>()
    forEachClassMentioning(Mention.reference(fade.offset)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (m in cls.methods) for (instruction in m.controlBody()) {
            if (instruction.controlField()?.toString() == fade.offset && instruction.opcode != Opcode.IGET) writes += cls.type to m
        }
    }
    if (writes.size != 1 || writes.single().first != fade.owner) {
        return missing("the chat list's top bar offset is no longer written in one place of its own (${writes.size})")
    }
    val written = writes.single().second
    val setter = tgMutableClassDefBy(fade.owner).methods.singleOrNull { m ->
        m.name == written.name && m.returnType == "V" && m.parameterTypes.map(CharSequence::toString) == listOf("F")
    }
    if (setter == null || AccessFlags.STATIC.isSet(setter.accessFlags) || setter.implementation == null) {
        return missing("the chat list's top bar offset is no longer set through a method of its own that takes it")
    }
    val body = setter.controlBody()
    val self = setter.localRegisterCount()
    // The setter reads the offset first, to skip an unchanged one, so the write is the one put.
    val put = body.indexOfFirst { it.opcode == Opcode.IPUT && it.controlField()?.toString() == fade.offset }
    if (put < 0 || body[put].namedRegisters() != listOf(self + 1, self)) {
        return missing("the chat list's setter no longer keeps the offset it's handed")
    }
    // The stories row's height goes in the last local, below this and the offset, so one range call takes all three.
    if (self < 1) return missing("the chat list's setter has no local register for the stories row's height")
    if (self + 1 > 255) return missing("the chat list's setter keeps its offset in a register a result can't name")
    if (setter.reachedByJump(0)) return missing("the chat list's setter jumps back to its first instruction")
    try {
        setter.requireParameterIntact(WHAT, 0, listOf(put))
        setter.requireThisIntact(WHAT, listOf(put))
    } catch (changed: PatchException) {
        return missing("the chat list's setter no longer keeps the offset it's handed")
    }
    val outside = when {
        !AccessFlags.PUBLIC.isSet(tgMutableClassDefBy(fade.owner).accessFlags) || !AccessFlags.PUBLIC.isSet(setter.accessFlags) ->
            "the chat list's setter can't be run from outside the chat list"
        else -> null
    }
    return SearchFieldPin(setter, "${fade.limit.definingClass}->${fade.limit.name}()I", fade.limitCall, null, outside)
}
