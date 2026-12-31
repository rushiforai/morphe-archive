package me.toidicakhia.patches.t2s

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY

/**
 * AdMob banners are placed in the file/text reader, type-and-speak and
 * TtsEaDialog screens through two base ad fragments: Ll/cp (banner unit
 * 9024478060 for file.module.ADFragment) and Ll/cq (1834177662 for
 * typespeak.ADFragment and 1845835668 for Ll/e). Their g1(ZZ) is the single
 * place that attaches the AdView fragment (Ll/u or Ll/en2), so returning early
 * there removes every banner placement without leaving the ad units reachable.
 * The "Go Pro" upsell (GoProFragment) is hidden by the Unlock Pro patch.
 */
@Suppress("unused")
val t2sRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Removes the AdMob banner ads from the file, text, type-and-speak and dialog screens.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)

    execute {
        // File/text and type-and-speak banner hosts.
        T2sFileBannerAdShowFingerprint.matchSingle().method.returnEarly()

        // TtsEaDialog banner host.
        T2sDialogBannerAdShowFingerprint.matchSingle().method.returnEarly()
    }
}
