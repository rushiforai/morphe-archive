package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.chat.instructionList
import io.github.jordanwoodson.patches.twitch.chat.methodRef
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.requireFreeRegister
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch
import io.github.jordanwoodson.patches.twitch.tipping.filterUiFlag

private const val CHAT_MODE_CLASS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchChatMode;"
private const val HIDE_BUTTON = "hide_chat_mode_button"
private const val SELECTED_MODES = "chat_mode_button_selected"

/** Both switches start off: Twitch shows the button and takes it through every chat mode. */
internal val chatModeButtonSettings
    get() = arrayOf(
        SwitchSetting(HIDE_BUTTON, "Hide chat mode button",
            "The chat mode button in the native player's landscape controls. Double-tapping the video still " +
                "changes the chat mode.",
            Section.INTERFACE, default = false),
        SwitchSetting(SELECTED_MODES, "Chat mode button: selected modes only",
            "The chat mode button in the native player's landscape controls skips the modes you unchecked under " +
                "Chat switching shortcut in Twitch's player settings, as double-tapping the video does.",
            Section.INTERFACE, default = false),
    )

/**
 * The chat mode button in the native live player's landscape controls (issue 109). Twitch's "Chat switching
 * shortcut" setting only governs double-tapping the video: the button always shows, and goes through every chat
 * mode (its tooltip says "all 3 chat modes").
 */
internal fun BytecodePatchContext.chatModeButton() {
    // Hide: the button's flag in the controls' view state, and that of the tooltip pointing at it.
    filterUiFlag(BottomControlsViewStateFingerprint, ", isChatVisibilityToggleVisible=", "$CHAT_MODE_CLASS->buttonVisible(Z)Z")
    filterUiFlag(BottomControlsViewStateFingerprint, ", isTooltipVisible=", "$CHAT_MODE_CLASS->buttonVisible(Z)Z")

    // Selected modes: the button shows and switches to `mode.nextChatMode(oneChatAvailable, values().toList())`;
    // the list goes through the extension, which leaves out the modes unchecked in Twitch's preferences. The
    // extension reads the preferences by key, so they must still be the ones Twitch declares.
    ChatSwitchingShortcutFingerprint.twitchMatch("chat switching shortcut preferences")
    val method = ChatModeButtonNextFingerprint.twitchMatch("chat mode button's next mode").method
    val instructions = method.instructionList()
    val next = instructions.indices.singleOrNull { instructions[it].methodRef?.name == "nextChatMode" }
        ?: throw PatchException("Twitch: unexpected chat mode button state")
    val modes = (instructions[next] as? FiveRegisterInstruction)?.takeIf { it.registerCount == 3 }?.registerE
        ?: throw PatchException("Twitch: unexpected chat mode button call")
    method.requireNotBranchTarget(next, "chat mode button's next mode")
    // The list is made for this call alone.
    method.requireFreeRegister(next + 1, modes, "chat mode list")
    method.addInstructions(next, """
        ${invokeStatic("$CHAT_MODE_CLASS->buttonModes(Ljava/util/List;)Ljava/util/List;", modes)}
        move-result-object v$modes
    """)
}
