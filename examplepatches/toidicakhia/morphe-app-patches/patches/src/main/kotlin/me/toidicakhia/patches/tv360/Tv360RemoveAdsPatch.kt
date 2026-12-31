package me.toidicakhia.patches.tv360

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.TV360_COMPATIBILITY

/**
 * TV360 serves all of its third-party ads through the bundled Wiinvent SDK
 * (VAST/IMA in-stream ads, display and overlay banners, and welcome ads).
 * Every ad type is triggered by a single SDK entry point; stopping those
 * entry points leaves the content player untouched, so playback continues
 * without an ad break. `SplashActivity.requestWelcomeAds` is short-circuited
 * to `finishWelcomeAds()` so the splash screen skips welcome ads and
 * continues straight to home.
 */
@Suppress("unused")
val tv360RemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Removes Wiinvent in-stream video ads, display and overlay banner ads, and welcome video ads.",
    default = true,
) {
    compatibleWith(TV360_COMPATIBILITY)
    dependsOn(tv360PairIpBypassPatch)

    execute {
        // In-stream VAST/IMA ads (live, VOD and short videos).
        InStreamManagerRequestAdsFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // Banner-style in-stream ads used by the combo/VAST welcome ad layouts.
        BannerInStreamManagerRequestAdsFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // Display, overlay and legacy banner requests in the home, detail and
        // player screens.
        DisplayBannerManagerRequestAdsFingerprint.matchSingle().method.addInstructions(0, "return-void")
        OverlayBannerManagerRequestAdsFingerprint.matchSingle().method.addInstructions(0, "return-void")
        BannerManagerRequestAdsFingerprint.matchSingle().method.addInstructions(0, "return-void")

        // Skip the welcome ad setup entirely: the stock callback path would
        // otherwise wait for a welcome ad that is never requested.
        SplashActivityRequestWelcomeAdsFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-direct {p0}, Lcom/viettel/tv360/ui/login/SplashActivity;->finishWelcomeAds()V
                return-void
            """.trimIndent(),
        )
    }
}
