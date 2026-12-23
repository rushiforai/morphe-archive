package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesOp

internal const val HIDE_BUTTON = "hide_chat_mode_button"
internal const val SELECTED_MODES = "chat_mode_button_selected"

/**
 * The chat mode button of the React Native theatre's landscape controls (issue 109), which has the native player's
 * rules: it always shows, and goes through every chat mode, while double-tapping the video keeps to the modes checked
 * in Twitch's settings.
 */
internal fun HermesBundle.chatModeButton() {
    // PlayerControlsOverlay draws the button for a truthy onChatModeCycle. A double tap has a callback of its own.
    falseProperty("PlayerControlsOverlay", "onChatModeCycle", HIDE_BUTTON, defaultEnabled = false)
    chatModeButtonModes()
}

/**
 * useTheatreLayoutMode is given every mode (`cycleableModes`) and the checked ones, from which it makes
 * `enabledCycleModes`: all of them again when fewer than two are checked. Two things take every mode, for the button
 * alone: `buttonNextMode`, behind a memo check, and the cycle callback when it is called with `useShortcuts: false`.
 * Both read the enabled ones instead.
 */
private fun HermesBundle.chatModeButtonModes() {
    val layout = function("useTheatreLayoutMode")
    val every = match(layout, "45 modes props ?? ${id16("cycleableModes")}")["modes"]
    val stored = matches(layout, "37 env slot modes").filter { it["modes"] == every }.singleOrNull()
        ?: throw PatchException("Twitch: unexpected cycleable chat modes")
    // enabledCycleModes is stored for the callback, whose own memo check compares both lists.
    val chosen = match(layout, "37 env slot chosen 5e check cache ?? d6 ?? check every 5e check cache ?? d6 ?? check chosen")
    // buttonNextMode's memo check on (every mode, the previous mode, the mode), then the list it searches.
    val next = match(layout, "5e check cache memo d6 ?? check every 5e check cache ?? d6 ?? check previous " +
        "5e check cache ?? d6 ?? check mode 5e check cache ?? af ?? 10 list every d6 08 list undefined 3b list ?? ??")
    val save = matches(layout, "8b number memo 60 cache number every").filter { it["memo"] == next["memo"] }.singleOrNull()
        ?: throw PatchException("Twitch: unexpected memo of the chat mode button's next mode")
    // The hook's result, at the end, still takes enabledCycleModes from the register it was stored from.
    val result = instructions(layout).last { it.op == HermesOp.NEW_OBJECT_WITH_BUFFER || it.op == HermesOp.NEW_OBJECT_WITH_BUFFER_LONG }
    val slot = objectKeys(result).indexOf("enabledCycleModes")
    val returned = matches(layout, "52 result value %02x".format(slot)).lastOrNull { it.at > result.offset && it["result"] == result.u8(1) }
    if (listOf(chosen, next, save).any { it["every"] != every } || chosen["env"] != stored["env"] ||
        chosen["cache"] != next["cache"] || save["cache"] != next["cache"] || slot < 0 || returned?.get("value") != chosen["chosen"]) {
        throw PatchException("Twitch: unexpected chat mode button's next mode")
    }
    val enabled = chosen["chosen"].toByte()
    fun enabledAt(at: Int, size: Int, operand: Int) {
        val before = layout.body.copyOfRange(at, at + size)
        replaceAt(layout, SELECTED_MODES, at, before, before.copyOf().also { it[operand] = enabled }, defaultEnabled = false)
    }
    enabledAt(next.at + 4, 4, 3)
    enabledAt(next.at + 30, 3, 2)
    enabledAt(save.at + 3, 4, 3)

    // `modes = useShortcuts ? environment[enabled] : environment[every]`
    val cycle = closureUsing(layout, "chat mode cycle", reads = listOf("toMode", "useShortcuts"))
    val pick = match(cycle, "b1 09 shortcuts 3b modes env every af 06 3b modes env enabled")
    if (pick["every"] != stored["slot"] || pick["enabled"] != chosen["slot"]) throw PatchException("Twitch: unexpected chat mode cycle")
    replaceAt(cycle, SELECTED_MODES, pick.at + 3, pick.bytes("3b modes env every"), pick.bytes("3b modes env enabled"),
        defaultEnabled = false)
}
