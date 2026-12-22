package app.morphe.patches.linkex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.linkex.Constants.COMPATIBILITY_LINKEX

private const val AUTO_CLOSE_PROPERTY = "morphe.linkex.autoclose"

// google_mobile_ads plugin: sends the "onRewardedAdUserEarnedReward" event to Dart.
// Signature: (int adId, RewardItem item)
internal object AdMobRewardedEarnedEventFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "onRewardedAdUserEarnedReward",
        "rewardItem",
    ),
)

// FullScreenContentCallback.onAdShowedFullScreenContent -> sends the event to Dart.
internal object AdMobShowedFullScreenContentFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "onAdShowedFullScreenContent",
    ),
)

internal object AdActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/AdActivity;",
    name = "onResume",
    returnType = "V",
)

@Suppress("unused")
val rewardedAdPatch =
    bytecodePatch(
        name = "Instant Rewarded Ads",
        description = "Grants the AdMob reward as soon as a rewarded ad is shown and closes the ad automatically.",
    ) {
        compatibleWith(COMPATIBILITY_LINKEX)

        execute {
            val rewardMethod = AdMobRewardedEarnedEventFingerprint.method
            val rewardItemType = rewardMethod.parameterTypes[1].toString()

            // 1. When the ad is shown, fire the reward event (rewardItem = 1:"File Preview")
            //    and flag AdActivity to close itself.
            //    In the target method: v0 = event sender, p0 = adId (reassigned before return).
            AdMobShowedFullScreenContentFingerprint.method.apply {
                val lastIndex = implementation!!.instructions.count() - 1
                addInstructions(
                    lastIndex,
                    """
                    new-instance v1, $rewardItemType
                    const/4 v2, 0x1
                    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                    move-result-object v2
                    const-string v3, "File Preview"
                    invoke-direct {v1, v2, v3}, $rewardItemType-><init>(Ljava/lang/Integer;Ljava/lang/String;)V
                    invoke-virtual {v0, p0, v1}, ${rewardMethod.definingClass}->${rewardMethod.name}(I$rewardItemType)V

                    const-string v1, "$AUTO_CLOSE_PROPERTY"
                    const-string v2, "1"
                    invoke-static {v1, v2}, Ljava/lang/System;->setProperty(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    """.trimIndent(),
                )
            }

            // 2. Close the full-screen ad as soon as AdActivity resumes (once).
            //    Index 3 = right after super.onResume().
            AdActivityOnResumeFingerprint.method.addInstructions(
                3,
                """
                const-string v0, "$AUTO_CLOSE_PROPERTY"
                invoke-static {v0}, Ljava/lang/System;->clearProperty(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v0
                if-eqz v0, :skip_close
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                :skip_close
                """.trimIndent(),
            )
        }
    }
