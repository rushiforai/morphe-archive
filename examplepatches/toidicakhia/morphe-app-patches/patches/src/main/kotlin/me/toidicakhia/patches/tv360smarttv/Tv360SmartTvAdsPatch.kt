package me.toidicakhia.patches.tv360smarttv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.TV360_SMARTTV_COMPATIBILITY

/**
 * TV360 SmartTV plays Wiinvent in-stream video ads through ExoPlayer's IMA
 * integration. The ad request is built and prepared in `playerV2.c.o(boolean)`;
 * short-circuiting it leaves `playerV2.c.t` null so the player wraps the
 * content media source without `AdsMediaSource`, removing pre-roll/mid-roll
 * ads before a channel or video starts.
 *
 * Reporting the Wiinvent remote enable switch as off also makes the splash
 * and home flows skip the startup welcome video ad, disables banner
 * eligibility and cancels the ad tracking worker.
 */
@Suppress("unused")
val tv360SmartTvRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Removes Wiinvent in-stream pre-roll/mid-roll video ads, the startup welcome video ad and Wiinvent banner ad slots.",
    default = true,
) {
    compatibleWith(TV360_SMARTTV_COMPATIBILITY)

    execute {
        InStreamAdsSetupFingerprint.matchSingle().method.addInstructions(0, "return-void")
        WiinventConfigEnableFingerprint.matchSingle().method.returnEarly(0)
    }
}
