package io.github.jordanwoodson.patches.twitch.chat

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.shared.hermes.HermesOp
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle

internal const val HIDE_SHARED_CHAT_LABEL = "hide_shared_chat_label"
internal const val RELOAD_CHAT_HISTORY = "reload_chat_history"

private const val J_NOT_GREATER_LONG = 0xcb

/**
 * RN theatre: CohostButtonComponent's label is "Live With" for guests, and "Sharing Chat With" or "Live and Sharing
 * Chat With" when `sharedChatOthers.length > 0`. That branch returns null instead (no button). It comes after the
 * component's last hook, and nothing before it is written to the memo cache for the branch, so the button is back
 * as soon as the shared chat ends.
 */
internal fun HermesBundle.hideSharedChatLabel() {
    val button = function("CohostButtonComponent")
    val code = instructions(button)
    // GetByIdShort n, others, "length"; JNotGreaterLong past, n, 0; GetByIndex label, memo, 12
    val branch = code.indices.filter { code[it].opcode == J_NOT_GREATER_LONG }.singleOrNull()
        ?.takeIf { it > 0 && it + 1 < code.size && code[it - 1].propertyId() == stringId("length") }
        ?: throw PatchException("Twitch: CohostButtonComponent's shared chat branch changed")
    val first = code[branch + 1]
    val past = code[branch].target() ?: throw PatchException("Twitch: CohostButtonComponent's shared chat branch changed")
    // The two labels, and only they, are made in the branch.
    val messages = code.filter { it.op == HermesOp.NEW_OBJECT_WITH_BUFFER || it.op == HermesOp.NEW_OBJECT_WITH_BUFFER_LONG }
        .filter { objectKeys(it) == listOf("defaultMessage", "id") }
    val labels = messages.filter { it.offset > first.offset && it.offset < past }
    if (labels.size != 2 || messages.size != 4 || first.op != HermesOp.GET_BY_INDEX || first.bytes.size != 4) {
        throw PatchException("Twitch: CohostButtonComponent's labels changed")
    }
    replaceInstruction(button, HIDE_SHARED_CHAT_LABEL, first,
        byteArrayOf(HermesOp.LOAD_CONST_NULL.toByte(), first.bytes[1], HermesOp.RET.toByte(), first.bytes[1]),
        defaultEnabled = false)
}

/**
 * RN chat: useChatHistoryLines gives a new chat store the recent messages, from `useQuery(CHAT_HISTORY_QUERY,
 * {variables, skip})`. Without a fetch policy Apollo answers from its cache once it has an answer, and the store takes
 * a history only once, so a chat opened a second time starts with the messages of the first. Leaving the Chat section
 * of an offline channel deletes its store, and coming back lost everything posted in between (issue 161).
 *
 * The options are made from the literal of another of Twitch's queries, `{variables, skip, fetchPolicy: 'network-only'}`:
 * the same two slots, filled by the same instructions, and the policy that always asks the server.
 */
internal fun HermesBundle.reloadChatHistory() {
    val history = function("useChatHistoryLines")
    val options = instructions(history).filter { it.op == HermesOp.NEW_OBJECT_WITH_BUFFER_LONG }
        .singleOrNull { objectKeys(it) == listOf("variables", "skip") }
        ?: throw PatchException("Twitch: useChatHistoryLines' query options changed")
    val networkOnly = literals.firstOrNull { literal ->
        literal.instruction.op == HermesOp.NEW_OBJECT_WITH_BUFFER_LONG &&
            literal.keys == listOf("variables", "skip", "fetchPolicy") &&
            literalValues(literal).let { it.size == 3 && it[2].type in 4..5 && string(it[2].value.toInt()) == "network-only" }
    } ?: throw PatchException("Twitch: no query with the options variables, skip and network-only")
    // NewObjectWithBufferLong dst, shape, values: this function's register, that literal's shape and values.
    val after = options.bytes.copyOfRange(0, 2) + networkOnly.instruction.bytes.copyOfRange(2, networkOnly.instruction.bytes.size)
    replaceInstruction(history, RELOAD_CHAT_HISTORY, options, after)
}
