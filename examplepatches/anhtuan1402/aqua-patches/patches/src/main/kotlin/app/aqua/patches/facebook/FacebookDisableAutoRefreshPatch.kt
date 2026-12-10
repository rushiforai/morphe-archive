package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object FbForceRefreshFeedFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
    filters = listOf(
        string("forceRefresh"),
        string("FetchCause"),
        string("AUTO_REFRESH"),
    ),
)

private object FbWarmStartRefreshFeedFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("J", "Ljava/lang/String;"),
    filters = listOf(
        string("maybeRefreshForWarmStart"),
        string("WARM_START"),
    ),
)

@Suppress("unused")
val facebookDisableAutoRefreshPatch = patch(
    name = "Disable feed auto-refresh",
    description = "Prevents Facebook from automatically refreshing and jumping your News Feed back to the top when returning to the app, while keeping manual pull-to-refresh working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("disableAutoRefreshRegistered")

        check(FbForceRefreshFeedFingerprint.matchAll(1..1).size == 1)
        FbForceRefreshFeedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1}, $FB_FEED->shouldBlockAutoRefresh(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :aqua_allow_refresh
                return-void
                :aqua_allow_refresh
                nop
            """.trimIndent(),
        )

        check(FbWarmStartRefreshFeedFingerprint.matchAll(1..1).size == 1)
        FbWarmStartRefreshFeedFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $FB_FEED->shouldBlockWarmStartRefresh()Z
                move-result v0
                if-eqz v0, :aqua_allow_warm_start
                const/4 v0, 0x0
                return v0
                :aqua_allow_warm_start
                nop
            """.trimIndent(),
        )
    }
}
