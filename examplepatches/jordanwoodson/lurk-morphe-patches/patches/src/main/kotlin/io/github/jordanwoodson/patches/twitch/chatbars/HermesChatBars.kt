package io.github.jordanwoodson.patches.twitch.chatbars

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.clips.address
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction
import io.github.jordanwoodson.patches.twitch.shared.HermesMatch
import io.github.jordanwoodson.patches.twitch.shared.HermesOp

internal const val HIDE_HEADER = "chat_hide_landscape_header"
internal const val HIDE_INPUT = "chat_hide_input"

/** What the React Native theatre calls chat beside the video in landscape. */
private const val COLUMN = "landscape-column-chat"

/**
 * The bar above chat beside the video ("Chat" or "Shared chat", Follow and Subscribe, the leaderboard and the
 * extensions button). TheatreContent makes it behind two checks that jump past it with null in its register, and the
 * layout draws no bar for null. The second check also loads that null again, which leaves room for a third: in these
 * 16 bytes the checks become short jumps to one long jump past the bar, which chat beside the video runs into.
 */
internal fun HermesBundle.hideChatColumnHeader() {
    val content = function("TheatreContent")
    val guard = chatHeaderGuard(content)
    val (first, second) = listOf(guard.at + 2, guard.at + 10).map { at -> at + s32(content, at + 1) }
    if (first != second) throw PatchException("Twitch: the chat header's checks go to different places")
    val code = guard.match.bytes("94 header b3 09 first b3 06 second b3 08 %02x b0".format(guard.column)) + address(first - (guard.at + 11))
    replaceAt(content, HIDE_HEADER, guard.at, content.body.copyOfRange(guard.at, guard.at + 16), code, defaultEnabled = false)
}

/**
 * `header = null; if (!first) skip; header = null; if (!second) skip;` then the bar's own code, which lays it out as a
 * row where [ChatHeaderGuard.column], `mode === "landscape-column-chat"`, is true.
 */
internal fun HermesBundle.chatHeaderGuard(content: HermesFunction): ChatHeaderGuard {
    val row = creates("flexDirection", "alignItems", "justifyContent", "width")
    val code = instructions(content)
    val (guard, column) = matches(content, "94 header b4 ?? ?? ?? ?? first 94 header b4 ?? ?? ?? ?? second 44 ?? ?? ?? ${id8("jsxs")}")
        .mapNotNull { guard ->
            val bar = code.dropWhile { it.offset < guard.end }.take(16)
            val at = bar.indexOfFirst { it.op == HermesOp.JMP_FALSE }
            val style = bar.getOrNull(at + 1)?.takeIf { at >= 0 && row(it) }
            if (style == null) null else guard to bar[at].u8(2)
        }.singleOrNull() ?: throw PatchException("Twitch: unexpected chat header in TheatreContent")
    // The last comparison with the mode before it is that flag.
    val compared = matches(content, "${loadsString("text", COLUMN)} 17 column mode text").lastOrNull { it.at < guard.at }
        ?.takeIf { it["column"] == column } ?: throw PatchException("Twitch: the chat header isn't laid out by chat mode")
    requireConstantKept(content, column, compared.end, guard.at, "Hide landscape chat header")
    return ChatHeaderGuard(guard, column)
}

internal class ChatHeaderGuard(val match: HermesMatch, val column: Int) {
    val at get() = match.at
}

/**
 * The message box: ChatArea has one callback that makes the ChatComposerBar, below the messages in the same column, so
 * null instead of it leaves its place to them. It returns null where it works out `isLandscapeColumn`: for
 * "In landscape" while that is true, for "Always" in any mode. Twitch checks its reference to the text field before
 * using it.
 */
internal fun HermesBundle.hideChatInput() {
    val composer = closureUsing(function("ChatArea"), "chat composer", reads = listOf("ChatComposerBar"))
    val column = match(composer, "${loadsString("text", COLUMN)} 17 column mode text 52 props column slot")
    val at = column.end - 8
    codeChoice(composer, HIDE_INPUT, at, column.bytes("17 column mode text 52 props column slot"), mapOf(
        // JStrictNotEqual past the eight bytes; LoadConstNull; Ret. Elsewhere the property stays the literal's null.
        "1" to column.bytes("d6 08 mode text 94 column 76 column"),
        "2" to column.bytes("94 column 76 column 00 00 00 00"),
    ))
}

private fun s32(function: HermesFunction, at: Int) =
    (0..3).fold(0) { value, i -> value or ((function.body[at + i].toInt() and 255) shl (8 * i)) }
