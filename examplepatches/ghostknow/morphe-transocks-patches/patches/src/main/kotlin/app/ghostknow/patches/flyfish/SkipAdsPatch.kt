package app.ghostknow.patches.flyfish

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_FLYFISH

/**
 * Skip the ads but still perform the action that would have followed them.
 *
 * Fly Fish's only ad is a Google RewardedAd. It is reached through the connect
 * button: while disconnected, X() calls V(); when V() is true it shows the
 * AdSubsFragment "watch ad / subscribe" dialog instead of connecting, and the
 * "watch ad" button calls MainActivity.d(), which loads and shows the RewardedAd.
 * When the reward is earned (or the ad fails to load) the inner callback
 * MainActivity$b.c() runs the post-ad continuation: clear the busy flag, hide the
 * loading indicator, set the connecting status and call Y(C) to connect.
 *
 * This patch short-circuits both ad points so the continuation still runs:
 *
 *  1. MainActivity.V() is forced to false, so the connect button connects directly
 *     and the AdSubsFragment prompt dialog never appears.
 *  2. MainActivity.d() is replaced with a direct call to the continuation
 *     (new MainActivity$b().c()), so if the "watch ad" action ever fires it skips
 *     the video and connects immediately instead of loading/showing a RewardedAd.
 *
 * The net effect: no ad is ever shown, and the post-ad action (connect) still runs.
 *
 * Note: the server-distributed machine list is untouched; this only removes the
 * client-side ad gates.
 */
@Suppress("unused")
val skipAdsPatch = patch(
    name = "Skip ads",
    description = "Skips the ad prompt dialog and the rewarded video and connects directly, while still running the post-ad continuation (connect).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLYFISH)

    execute {
        // Gate 1: the connect button no longer shows the AdSubsFragment "watch ad /
        // subscribe" dialog; X() takes the V()==false branch and connects directly.
        ShowAdSubsPromptFingerprint.method.returnEarly(false)

        // Gate 2: if the "watch ad" action does fire, skip the RewardedAd load/show
        // and run the post-ad continuation directly. MainActivity$b.c() clears the
        // busy flag, hides the loading indicator, sets the connecting status and
        // calls Y(C) to connect — the same continuation that runs after a reward.
        ShowRewardedAdFingerprint.method.addInstructions(
            0,
            """
            new-instance v0, Lcom/backcn/ss/ui/activity/MainActivity${"$"}b;
            invoke-direct {v0, p0}, Lcom/backcn/ss/ui/activity/MainActivity${"$"}b;-><init>(Lcom/backcn/ss/ui/activity/MainActivity;)V
            invoke-virtual {v0}, Lcom/backcn/ss/ui/activity/MainActivity${"$"}b;->c()V
            return-void
            """.trimIndent(),
        )
    }
}
