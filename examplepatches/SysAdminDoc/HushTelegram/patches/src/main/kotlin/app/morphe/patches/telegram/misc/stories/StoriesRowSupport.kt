/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.stories

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.apps.GET_CHAT_BY_ID
import app.morphe.patches.telegram.misc.apps.TL_CHAT
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.classDefsMentioning
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.names.addInstructions
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

/** A chat the story row is about to take: back as it was, or null for one you aren't in. */
internal const val STORY_ROW_CHAT = "$STORIES->rowChat(Ljava/lang/Object;)Ljava/lang/Object;"

/** What StoriesController logs when one peer's new stories name a chat it can't find, and then skips them. */
internal const val STORY_PEER_LOG = "StoriesController can't apply story chat == null"

/** What StoriesController logs as it starts on the whole story list, from the server or its cache. */
internal const val STORY_LIST_LOG = " processAllStoriesResponse {"

/** What the check adds right after Telegram's chat lookup. */
internal const val STORY_ROW_CHECK_SIZE = 3

/** One place the story row looks up a channel's or group's chat and skips the peer when there's none. */
internal class StoryRowSite(val method: MutableMethod, val result: Int, val register: Int) {
    fun apply(target: MutableMethod = method) {
        val call = if (register < 16) "invoke-static {v$register}" else "invoke-static/range {v$register .. v$register}"
        target.addInstructions(result + 1, """
            $call, $STORY_ROW_CHAT
            move-result-object v$register
            check-cast v$register, $TL_CHAT
        """)
    }
}

/**
 * Both places the story row takes a channel or group in, or [missing], why this build can't keep
 * the row to the chats you're in. Both or neither: one place left open lets the channel back in.
 */
internal class StoryRowPlan(val sites: List<StoryRowSite>, val missing: String?) {
    /** Why the switch has to stay out with the app untouched, or null when both sites take the check. */
    fun rehearse(): String? {
        if (missing != null) return missing
        return try {
            sites.forEach { site -> site.apply(MutableMethod(ImmutableMethod.of(site.method))) }
            null
        } catch (failed: Exception) {
            "the story row's chat check doesn't compile (${failed.javaClass.simpleName}: ${failed.message})"
        }
    }

    fun apply() {
        if (missing == null) sites.forEach { it.apply() }
    }
}

/** Why this build's story row can't take the check. */
private class RowUnfit(why: String) : Exception(why)

private fun rowFits(ok: Boolean, why: String) {
    if (!ok) throw RowUnfit(why)
}

/**
 * Telegram's story row above the chat list takes a channel or group in two ways: the whole list
 * (processAllStoriesResponse, from the server or the cache) and one peer's new stories (a story
 * update, or a channel's stories loaded because you opened or previewed it). Each looks the chat up
 * with MessagesController.getChat and skips the peer only when that's null; neither asks whether
 * you're in it, so a channel you only looked at stays in the row. The check goes right after each
 * lookup and turns a chat you aren't in into that same null.
 */
internal fun BytecodePatchContext.resolveStoryRow(): StoryRowPlan = try {
    StoryRowPlan(listOf(storyRowSite(STORY_LIST_LOG, "the story list"), storyRowSite(STORY_PEER_LOG, "one peer's new stories")), null)
} catch (unfit: RowUnfit) {
    StoryRowPlan(emptyList(), unfit.message)
}

private fun BytecodePatchContext.storyRowSite(anchor: String, what: String): StoryRowSite {
    val found = classDefsMentioning(Mention.string(anchor)).flatMap { classDef ->
        classDef.methods.filter { method -> method.controlBody().any { it.opcode in STRINGS && it.controlString() == anchor } }
    }
    rowFits(found.size == 1, "${found.size} methods log \"${anchor.trim()}\", not one")
    val method = found.single()
    val body = method.controlBody()
    val lookups = body.indices.filter { body[it].controlRef() == GET_CHAT_BY_ID }
    rowFits(lookups.size == 1, "$what looks a chat up ${lookups.size} times, not once")
    val call = lookups.single()
    val result = body.getOrNull(call + 1)
    rowFits(result?.opcode == Opcode.MOVE_RESULT_OBJECT, "$what doesn't keep the chat it looked up")
    val register = (result as OneRegisterInstruction).registerA
    // Telegram's own null test, right after the lookup, is what skips the peer for a null chat.
    val test = body.getOrNull(call + 2)
    rowFits(test?.opcode in NULL_TESTS && (test as OneRegisterInstruction).registerA == register,
        "$what no longer skips a chat it can't find")
    // The check goes in front of that test, so nothing else may land on the test and skip the check.
    val flow = ControlFlow.of(method)
    rowFits(flow.normal.indices.none { it != call + 1 && call + 2 in flow.normal[it] },
        "something else jumps to where $what tests the chat")
    rowFits(register < 256, "$what keeps the chat out of reach")
    return StoryRowSite(method.mutable(this), call + 1, register)
}

private val STRINGS = setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO)
private val NULL_TESTS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)

private fun Method.mutable(context: BytecodePatchContext): MutableMethod =
    context.tgMutableClassDefBy(definingClass).methods.single {
        it.name == name && it.returnType == returnType && it.parameterTypes == parameterTypes
    }
