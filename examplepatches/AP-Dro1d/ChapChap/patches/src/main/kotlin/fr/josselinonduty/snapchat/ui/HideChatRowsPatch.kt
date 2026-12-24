package fr.josselinonduty.snapchat.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import fr.josselinonduty.shared.prepend
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.core.spoofSignaturePatch

private const val UI_CHAT = "Lfr/josselinonduty/snapchat/UiChatList;"

// Anchor (14.33.1.0: Lm0w;->H(Lu0w;)V): binder of one Chat-feed row (`ff_item`; row view Lfmw;).
// Lu0w;->n0 is the Lxcu; FriendsFeedView model whose toString() carries `feedDisplayName=`.
// Lm0w;->n0 is the row's container FrameLayout (the RecyclerView item).
// The hook runs on every bind and checks the live SnapTweaks switches (My AI, Team Snapchat, AI,
// upsell and sponsored rows), so rows are restored correctly when RecyclerView recycles them.
object ChatRowBindFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    strings = listOf("FriendFeedItemViewBinding:onBind"),
)

// Shared hook (hidden dependency of the SnapTweaks menu patch).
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
