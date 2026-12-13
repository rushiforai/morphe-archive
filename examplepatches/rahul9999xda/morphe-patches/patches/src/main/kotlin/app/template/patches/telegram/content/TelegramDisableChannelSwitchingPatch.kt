package app.template.patches.telegram.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346ChannelSwitchCompletionAndroidFingerprint
import app.template.patches.telegram.Telegram1346ChannelSwitchCompletionWebFingerprint

/**
 * Disables Telegram's pull-down-to-switch-to-another-unread-channel action.
 * The 13.4.6 DEX path is vr1.G4()V, reached only from the message-list pull-down
 * completion handler and its animation callback. The generic RecyclerView scroll
 * path and all ordinary touch/scroll handling remain unchanged.
 */
@Suppress("unused")
val telegramDisableChannelSwitchingPatch = patch(
    name = "Disable channel switching",
    description = "Disables the pull-down gesture that switches to another unread channel.",
    default = false,
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    execute {
        val methods = listOf(
            Telegram1346ChannelSwitchCompletionAndroidFingerprint,
            Telegram1346ChannelSwitchCompletionWebFingerprint,
        ).mapNotNull { it.methodOrNull }.distinct()
        if (methods.isNotEmpty()) {
            require(methods.size == 1) {
                "Expected exactly one Telegram 13.4.6 channel-switch completion method, found ${methods.size}"
            }
            // This method is the final navigation operation for the pull gesture.
            // Its two DEX call sites are exclusively the gesture release and its
            // completion callback. Leaving the visual pull/scroll code untouched
            // avoids affecting normal message-list scrolling and overscroll.
            methods.single().addInstructions(0, "return-void")
        }
    }
}
