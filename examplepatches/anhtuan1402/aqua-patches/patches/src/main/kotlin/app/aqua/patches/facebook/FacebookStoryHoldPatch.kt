package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel

private object FbStoryMoveToNextBucketFingerprint : Fingerprint(
    name = "moveToNextBucketOrThreadOrExit",
    returnType = "V",
    filters = listOf(
        string("StoryViewerNavigationDelegate.moveToNextBucketOrThreadOrExit"),
    ),
)

@Suppress("unused")
val facebookStoryHoldPatch = patch(
    name = "Hold Stories at the end",
    description = "Prevents Facebook Stories from auto-advancing when a photo timer or video ends; " +
        "tap or swipe still advances normally. Configurable in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("storyHoldRegistered")

        check(FbStoryMoveToNextBucketFingerprint.matchAll(1..1).size == 1)
        val method = FbStoryMoveToNextBucketFingerprint.method
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p2 .. p2}, $FB_PRIVACY->shouldHoldStory(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :aqua_allow_advance
                return-void
            """.trimIndent(),
            ExternalLabel("aqua_allow_advance", method.getInstruction(0)),
        )
    }
}
