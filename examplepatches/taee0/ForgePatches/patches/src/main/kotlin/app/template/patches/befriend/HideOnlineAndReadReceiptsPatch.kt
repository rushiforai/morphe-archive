package app.template.patches.befriend

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BEFRIEND

/**
 * Stops the app from telling other users that you read their messages and that you are online.
 *
 * Read receipts
 * -------------
 * `ChatRoomViewModel.sendReadReceiptIfNeeded()` is the only place that calls
 * `ChatService.sendReadReceipt()` (`POST v2/conversations/lastReadTimestamps`). Returning
 * immediately from it means the "last read" timestamp is never uploaded, so the other side
 * never sees the message as read.
 *
 * Online status
 * -------------
 * The presence socket (`wss://node-presence.guppir.info`) stays connected, but the profile
 * flag the server uses to decide whether to show you as online is forced to `false`:
 *
 *  - `ShowOnlineRequest` is built with `showOnline = false` no matter what the toggle says.
 *  - `VisibilityControlActivity.setupToggles()` immediately pushes that `false` to the server,
 *    so simply opening the Visibility Control screen once turns the setting off for good.
 *  - `ProfileResponse.getShowOnline()` always reports `false`, so the switch in the UI shows
 *    the real (off) state.
 */
@Suppress("unused")
val hideOnlineAndReadReceiptsPatch = patch(
    name = "Hide online status and read receipts",
    description = "Stops the app from sending read receipts and forces the \"show online status\" " +
        "profile setting off, so other users never see you as online or see that you read their messages."
) {
    compatibleWith(COMPATIBILITY_BEFRIEND)

    execute {
        // Never upload the last read timestamp.
        SendReadReceiptFingerprint.method.addInstructions(0, "return-void")

        // Every ShowOnlineRequest is created with showOnline = false.
        ShowOnlineRequestCtorFingerprint.method.addInstructions(0, "const/4 p1, 0x0")

        // Push showOnline = false to the server as soon as the Visibility Control screen opens.
        SetupTogglesFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-direct {p0, v0}, Lcom/guppir/swipr/ui/VisibilityControlActivity;->updateShowOnlineToggle(Z)V
            """
        )

        // The UI always shows the "show online" switch as off.
        ShowOnlineGetterFingerprint.method.returnBoxedBooleanEarly(false)
    }
}
