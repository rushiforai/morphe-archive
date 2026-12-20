package app.ghostknow.patches.rummikub

import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_RUMMIKUB

/**
 * Remove every ad Rummikub shows, while keeping the reward flow.
 *
 * All ads in the game go through BaseAdsMaster, so the patch rewrites seven
 * spots of the native IL2CPP library (see [Il2CppNativePatches]):
 *
 *  - BaseAdsMaster.Init and BaseAdsMaster.LoadAds become a bare ret, so the
 *    ad SDK, consent and dynamic ad settings are never initialized and no ad
 *    is ever loaded.
 *  - The delayed loader and the interstitial coroutine end immediately; the
 *    interstitial state machine reports false and the flow that was waiting
 *    for it continues unchanged.
 *  - The three reward coroutines (ShowAnyAd, ShowRewardedAd,
 *    ShowRewardedInterstitial) set AdsMaster.RewardPending = true before
 *    ending, so BaseFlowMaster.ShowAnyAdPreferRewarded still sees a finished
 *    rewarded ad and runs the reward: coins are credited through the normal
 *    post-ad flow, exactly like after a real video.
 *
 * The net effect: no interstitial, rewarded video or rewarded interstitial is
 * ever shown, and the reward that would have followed an ad still arrives.
 *
 * Note: the amount of the reward is not changed here; use the "Boost
 * rewarded video reward" patch for that.
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Removes all ads (interstitial, rewarded video and rewarded interstitial) while keeping the reward flow that runs after each ad.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUMMIKUB)

    execute {
        Il2CppNativePatches.applyToIl2Cpp(Il2CppNativePatches.ADS_SITES)
    }
}