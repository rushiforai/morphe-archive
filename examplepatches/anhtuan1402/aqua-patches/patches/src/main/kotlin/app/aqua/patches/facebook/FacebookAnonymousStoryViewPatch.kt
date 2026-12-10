package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object FbStorySeenReceiptsMutationFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("StorySeenReceiptsSeenTimeUpdateMutation"),
    ),
)

@Suppress("unused")
val facebookAnonymousStoryViewPatch = patch(
    name = "Anonymous Story view",
    description = "View friends' and pages' Facebook Stories without sending seen receipts. Configurable in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("anonymousStoryViewRegistered")

        check(FbStorySeenReceiptsMutationFingerprint.matchAll(1..1).size == 1)
        FbStorySeenReceiptsMutationFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $FB_PRIVACY->shouldBlockStorySeen()Z
                move-result v0
                if-eqz v0, :aqua_allow_seen
                const/4 v0, 0x0
                return v0
                :aqua_allow_seen
                nop
            """.trimIndent(),
        )
    }
}
