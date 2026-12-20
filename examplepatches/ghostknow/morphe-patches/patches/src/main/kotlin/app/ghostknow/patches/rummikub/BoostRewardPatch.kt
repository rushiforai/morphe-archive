package app.ghostknow.patches.rummikub

import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_RUMMIKUB

/**
 * Change the rewarded video coin reward from 100 to 10000.
 *
 * BaseGameSettings.GetRewardedVideoAdReward normally reads the reward from
 * the settings table (100 coins), possibly scaled by the player's coins and
 * level. The patch replaces its prologue with mov w0, #10000; ret, so the
 * method always returns 10000. Both the UI that offers the reward and the
 * actual credit call this same method, so the displayed amount and the
 * credited amount both become 10000.
 *
 * The reward is granted through the game's normal post-ad flow
 * (BaseFlowMaster.RewardedVideoAdCompleted -> DatabaseMaster.ModifyCoins).
 * Combined with the "Remove ads" patch it is credited immediately, without
 * watching a video; on its own it applies after every real rewarded video.
 */
@Suppress("unused")
val boostRewardPatch = patch(
    name = "Boost rewarded video reward",
    description = "Changes the coins granted per rewarded video from 100 to 10000.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUMMIKUB)

    execute {
        Il2CppNativePatches.applyToIl2Cpp(Il2CppNativePatches.REWARD_SITES)
    }
}