package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.methodCall

private const val LINKS = "Lapp/tweakbox/extension/reddit/ProfileLinks;"

/**
 * Reddit's community navigator: (navigator, context, community name, referrer, ...) builds the community pager screen.
 * The search Media grid and other surfaces open a post's community through it by name.
 */
private object CommunityRouteFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "L", "Landroid/content/Context;", "Ljava/lang/String;",
        "Lcom/reddit/analytics/goodvisits/screenreferrer/AnalyticsScreenReferrer;", "Ljava/lang/String;", "Z",
        "Lcom/reddit/common/subreddit/PendingPost;", "Lcom/reddit/common/subreddit/PostSubmitExperiences;", "Z", "I",
    ),
    filters = listOf(methodCall(returnType = "Lcom/reddit/screens/pager/v2/SubredditPagerV2Screen;")),
)

/** Opens the profile, as reddit.com does, when a community route names a profile's own u_ community. */
internal fun installProfileCommunityRoute() {
    CommunityRouteFingerprint.match().method.addInstructionsWithLabels(
        0,
        """
            invoke-static {p1, p2}, $LINKS->openProfile(Landroid/content/Context;Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :reddit
            return-void
            :reddit
            nop
        """,
    )
}
