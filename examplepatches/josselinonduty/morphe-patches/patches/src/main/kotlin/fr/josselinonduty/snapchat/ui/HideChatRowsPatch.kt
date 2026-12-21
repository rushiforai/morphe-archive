package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.featureFlagPatch
import fr.josselinonduty.snapchat.core.spoofSignaturePatch
import fr.josselinonduty.shared.prepend
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val UI_CHAT = "Lfr/josselinonduty/snapchat/UiChatList;"

// Anchor: the trace section name of the Chat-feed row binder's onBind(model, previous).
object ChatRowBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    strings = listOf("FriendFeedItemViewBinding:onBind"),
)

// Shared hook (hidden dependency): hides the row when its name is enabled by a patch below.
// p0/p1 are v16/v17 here: copy to v0/v1 (invoke-static cannot address them).
val chatRowHookPatch = bytecodePatch {
    compatibleWith(SNAPCHAT)
    dependsOn(spoofSignaturePatch)
    extendWith("extensions/snapchat.mpe")

    execute {
        ChatRowBindFingerprint.method.prepend(
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p1
                invoke-static {v0, v1}, $UI_CHAT->bind(Ljava/lang/Object;Ljava/lang/Object;)V
            """,
        )
    }
}

// Runs before the hook (prepended later => earlier in the method).
private fun enableRows(mask: Int) = ChatRowBindFingerprint.method.prepend(
    """
        const/4 v0, 0x$mask
        invoke-static {v0}, $UI_CHAT->enable(I)V
    """,
)

val hideMyAiPatch = snapBytecodePatch(
    name = "Hide My AI",
    description = "Removes the My AI row from the Chat list.",
) {
    dependsOn(chatRowHookPatch, featureFlagPatch("my_ai"))
    execute { enableRows(1) }
}

val hideTeamSnapchatPatch = snapBytecodePatch(
    name = "Hide Team Snapchat",
    description = "Removes the Team Snapchat row from the Chat list.",
) {
    dependsOn(chatRowHookPatch, featureFlagPatch("team_snapchat"))
    execute { enableRows(2) }
}
