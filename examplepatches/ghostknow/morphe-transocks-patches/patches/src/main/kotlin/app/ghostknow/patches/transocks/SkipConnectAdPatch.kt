package app.ghostknow.patches.transocks

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_TRANSOCKS

/**
 * Skip the post-connect interstitial ad and immediately claim the free-hours reward.
 *
 * After connecting to a free line, the app calls checkIsNeedShowConnectAd(onAdStatus).
 * That method displays a full-screen ad; when the user dismisses it, the app fires
 * onAdStatus(DISMISSED). That callback then calls reportInviteAccelerationSuccess(),
 * which POSTs to api/1/app/invite/accelerate with an AES-CBC encrypted payload
 * (hardcoded key "2C3d4E5f6G7h8I9j" / IV "C3d4E5f6G7h8I9j0") and credits the
 * account with free extension hours returned in accelerate_hours.
 *
 * This patch replaces checkIsNeedShowConnectAd with a stub that immediately fires
 * onAdStatus(DISMISSED) — skipping the ad display entirely while still triggering
 * the reward API call every time you connect.
 *
 * The server enforces a daily limit on how many hours can be credited; the patch
 * does not bypass that server-side cap.
 */
@Suppress("unused")
val skipConnectAdPatch = patch(
    name = "Skip connect ad and claim reward",
    description = "Skips the post-connect interstitial ad and immediately triggers the free-hours reward.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRANSOCKS)
    execute {
        // Replace the method body with a direct DISMISSED callback invocation.
        // The original body delegates to ConnectAction$DefaultImpls which loads and
        // shows the interstitial; we short-circuit it before anything is loaded.
        SkipConnectAdFingerprint.method.addInstructions(
            0,
            """
            sget-object v0, Lcom/example/fob_ads_lib/AdManager${"$"}FullScreenAdsStatus;->DISMISSED:Lcom/example/fob_ads_lib/AdManager${"$"}FullScreenAdsStatus;
            invoke-interface {p1, v0}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v0
            return-void
            """.trimIndent(),
        )
    }
}
