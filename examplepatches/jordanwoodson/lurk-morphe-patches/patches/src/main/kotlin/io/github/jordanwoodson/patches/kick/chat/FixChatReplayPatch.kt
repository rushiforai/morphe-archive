package io.github.jordanwoodson.patches.kick.chat

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.HermesInstruction
import io.github.jordanwoodson.patches.kick.shared.HermesOp
import io.github.jordanwoodson.patches.kick.shared.OTA_UPDATES_OFF
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "fix_chat_replay"

private fun fail(what: String): Nothing = throw PatchException("Kick: chat replay $what")

@Suppress("unused")
val fixChatReplayPatch = rawResourcePatch(
    name = "Fix chat replay",
    description = "Makes chat replay follow a recorded stream as it plays." + OTA_UPDATES_OFF,
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHermesPatch)
    execute {
        requestEveryWindow()
        showLatestUpToNow()
        kickSettings.add(SwitchSetting(KEY, "Fix chat replay",
            "Loads a recorded stream's chat as the video plays, also after seeking back. Kick's own replay rarely " +
                "loads any.",
            Section.CHAT, restart = true))
    }
}

/**
 * `useChatReplayData` loads a recorded stream's chat in windows of five seconds:
 *
 *     now = start + progress                                  // the player's position, in milliseconds
 *     from = max(start, now - now % window)                   // the window `now` is in
 *     useQuery({queryKey: ['ChatHistory', 'getMessagesByChannelV2', channel, start, iso(from)], queryFn, gcTime,
 *         enabled: progress !== null && progress % window === 0 && !!startedAt && ...})
 *
 * and shows the loaded messages sent up to `now`. The key names the window, so the query client asks for each
 * window once, when the position enters it. `enabled` also wants the position to be an exact multiple of the
 * window: Android's player reports it about once a second at whatever time it has, to the millisecond, so nearly no
 * window is ever asked for and the replay stays as it was. The edit makes that one test true. The other conditions
 * stay, and so does the rate, one request per window the video plays through or is moved into: the checks below
 * fail the patch unless the key still names the window that the removed test was about.
 */
private fun requestEveryWindow() {
    val hook = kickHermes.function("useChatReplayData")
    val code = kickHermes.instructions(hook)
    val options = code.singleOrNull(kickHermes.creates("queryKey", "queryFn", "gcTime", "enabled"))
        ?: fail("no longer makes one query")

    // `progress % window === 0`, between two tests that skip the rest of the condition.
    val tests = code.indices.filter { index ->
        code[index].opcode == HermesOp.MOD && code.getOrNull(index + 1)?.opcode == HermesOp.LOAD_CONST_ZERO &&
            code.getOrNull(index + 2)?.opcode == HermesOp.STRICT_EQ
    }
    val at = tests.singleOrNull() ?: fail("has ${tests.size} tests of the position against a window")
    val (remainder, zero, equal) = code.subList(at, at + 3)
    val before = code.getOrNull(at - 1)
    val after = code.getOrNull(at + 3)
    val enabled = equal.u8(1)
    if (setOf(equal.u8(2), equal.u8(3)) != setOf(remainder.u8(1), zero.u8(1)) || remainder.u8(1) == zero.u8(1) ||
        before?.opcode != HermesOp.JMP_FALSE || before.u8(2) != enabled || before.target() != after?.offset ||
        after?.opcode != HermesOp.JMP_FALSE || after.u8(2) != enabled) {
        fail("tests the position against a window differently")
    }
    val progress = remainder.u8(2)
    val window = remainder.u8(3)
    // The result becomes the query's `enabled`, the options object's last slot.
    val stored = code.singleOrNull {
        it.opcode == HermesOp.PUT_OWN_BY_SLOT_IDX && it.u8(1) == options.u8(1) && it.u8(3) == 3
    } ?: fail("no longer sets the query's enabled once")
    if (stored.u8(2) != enabled || stored.offset < equal.offset) fail("no longer enables the query with that test")

    // The window in the key: `now - now % window`, with the same window, becomes the key's last part.
    val windows = code.indices.filter { index ->
        val next = code.getOrNull(index + 1)
        index != at && code[index].opcode == HermesOp.MOD && next?.opcode == HermesOp.SUB &&
            next.u8(2) == code[index].u8(2) && next.u8(3) == code[index].u8(1)
    }
    val start = code[windows.singleOrNull() ?: fail("has ${windows.size} window starts")]
    if (start.u8(3) != window || start.offset > remainder.offset) fail("no longer takes the key's window from the tested one")
    kickHermes.requireConstantKept(hook, window, start.offset, remainder.offset, "chat replay window")
    val key = kickHermes.literals.singleOrNull { it.function.id == hook.id && it.keys == null }
        ?: fail("no longer starts its query key with one array")
    val names = kickHermes.literalValues(key).map { kickHermes.string(it.value.toInt()) }
    if (names != listOf("ChatHistory", "getMessagesByChannelV2")) fail("has another query key: $names")
    val array = code.indexOfFirst { it.offset == key.instruction.offset }
    val parts = code.filter { it.opcode == HermesOp.DEFINE_OWN_IN_DENSE_ARRAY && it.u8(1) == code[array].u8(1) }
    if (parts.map { it.u8(3) } != listOf(2, 3, 4) || code[array].offset < start.offset ||
        parts.last().offset > options.offset) {
        fail("no longer keys its query on the channel, the start and the window")
    }
    // The key's last part is the window's start as the request sends it: formatted by a call and kept for queryFn
    // right before the key is made.
    val from = parts.last().u8(2)
    val formatted = code.getOrNull(array - 2)
    val kept = code.getOrNull(array - 1)
    if (formatted?.opcode != HermesOp.CALL2 || formatted.u8(1) != from || formatted.offset < start.offset ||
        kept?.opcode != HermesOp.STORE_TO_ENVIRONMENT || kept.u8(3) != from) {
        fail("no longer puts the window's start in the key")
    }

    // `enabled = true` where the comparison was: its zero is loaded again, and the remainder is still taken.
    kickHermes.replaceInstruction(hook, KEY, equal,
        byteArrayOf(HermesOp.LOAD_CONST_ZERO.toByte(), zero.bytes[1], HermesOp.LOAD_CONST_TRUE.toByte(), enabled.toByte()))
}

/**
 * What the replay shows, the end of `useChatReplayData`:
 *
 *     latest = loaded.sort(byTime).slice(-50)
 *     useEffect(scrollToEnd)
 *     return latest.filter(sentUpTo(now))
 *
 * `loaded` is every window the query client still holds for the video, which it keeps for five minutes. Moving back
 * in the video leaves the later windows there: once they hold fifty messages, the latest fifty are all after `now`
 * and the replay is empty until the video reaches them again or they expire. The same instructions in another
 * order take the latest fifty of the messages sent up to `now`:
 *
 *     latest = loaded.sort(byTime).filter(sentUpTo(now)).slice(-50)
 *     useEffect(scrollToEnd)
 *     return latest
 *
 * The effect stays the hook's last, so React sees the same hooks in the same order. Kick made the filter's function
 * in the register of the environment, which the effect's function still needs here: it goes in the register of the
 * unsorted list instead, which `sort` leaves unused.
 */
private fun showLatestUpToNow() {
    val hook = kickHermes.function("useChatReplayData")
    val code = kickHermes.instructions(hook)
    val ops = listOf(HermesOp.GET_BY_ID_SHORT, HermesOp.LOAD_CONST_INT, HermesOp.CALL2, HermesOp.GET_BY_ID_SHORT,
        HermesOp.CREATE_CLOSURE, HermesOp.CALL2, HermesOp.GET_BY_ID_SHORT, HermesOp.CREATE_CLOSURE, HermesOp.CALL2,
        HermesOp.RET)
    val tail = code.takeLast(ops.size)
    if (tail.map { it.opcode } != ops) fail("no longer ends with slice, the scroll effect and filter")
    val getSlice = tail[0]
    val count = tail[1]
    val slice = tail[2]
    val getEffect = tail[3]
    val effectFunction = tail[4]
    val effect = tail[5]
    val getFilter = tail[6]
    val filterFunction = tail[7]
    val filter = tail[8]
    val sorted = getSlice.u8(2)
    val latest = slice.u8(1)
    val environment = filterFunction.u8(2)
    fun reads(instruction: HermesInstruction, property: String) = instruction.propertyId() == kickHermes.stringId(property)
    /** A Call2 as `result = callee.call(receiver, argument)`. */
    fun calls(call: HermesInstruction, callee: Int, receiver: Int, argument: Int) =
        call.u8(2) == callee && call.u8(3) == receiver && call.u8(4) == argument
    if (!reads(getSlice, "slice") || count.u32(2) != -50 || !calls(slice, getSlice.u8(1), sorted, count.u8(1)) ||
        !reads(getEffect, "useEffect") || !calls(effect, getEffect.u8(1), effect.u8(3), effectFunction.u8(1)) ||
        effectFunction.u8(2) != environment ||
        !reads(getFilter, "filter") || getFilter.u8(2) != latest ||
        !calls(filter, getFilter.u8(1), latest, filterFunction.u8(1)) || tail[9].u8(1) != filter.u8(1)) {
        fail("no longer shows the latest fifty messages sent up to now that way")
    }
    // The filter is the closure that compares a message's time; the effect's only scrolls.
    val sentUpTo = kickHermes.functions[filterFunction.u16(3)]
    if (kickHermes.instructions(sentUpTo).none(kickHermes.reads("created_at"))) fail("no longer filters by time")
    val sort = code[code.size - ops.size - 1]
    val unsorted = sort.u8(3)
    if (sort.opcode != HermesOp.CALL2 || sort.u8(1) != sorted || unsorted == sorted) fail("no longer sorts before slice")
    // Registers the new order writes while another value is still needed.
    val distinct = listOf(sorted, latest, unsorted, environment, count.u8(1), getEffect.u8(2), effect.u8(3))
    if (distinct.toSet().size != distinct.size || latest in listOf(getEffect.u8(1), effectFunction.u8(1), effect.u8(1))) {
        fail("shares registers between the list, the environment and React")
    }
    fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }
    val replacement =
        bytes(getFilter.opcode, latest, sorted, getFilter.u8(3), getFilter.u8(4)) +
            bytes(filterFunction.opcode, unsorted, environment, filterFunction.u8(3), filterFunction.u8(4)) +
            bytes(filter.opcode, latest, latest, sorted, unsorted) +
            bytes(getSlice.opcode, sorted, latest, getSlice.u8(3), getSlice.u8(4)) +
            count.bytes +
            bytes(slice.opcode, latest, sorted, latest, count.u8(1)) +
            getEffect.bytes + effectFunction.bytes + effect.bytes +
            bytes(tail[9].opcode, latest)
    kickHermes.replaceInstructions(hook, KEY, tail, replacement)
}
