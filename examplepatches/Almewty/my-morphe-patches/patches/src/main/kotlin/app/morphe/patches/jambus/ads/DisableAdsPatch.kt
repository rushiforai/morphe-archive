package app.morphe.patches.jambus.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.jambus.license.disableLicenseCheckPatch
import app.morphe.patches.jambus.shared.Constants.COMPATIBILITY_JAM_BUS

private const val AD_JNI_HELPER = "Lcom/facebook/appevents/a/AdJniHelper;"

/**
 * Tells the native game the ad p0 is loaded, without asking any ad network.
 * This also works where ad domains are blocked, where no ad would ever load.
 */
private const val REPORT_LOADED = """
    invoke-static {p0}, $AD_JNI_HELPER->nativeOnAdStartLoading(Ljava/lang/String;)V
    invoke-static {p0}, $AD_JNI_HELPER->nativeOnAdLoaded(Ljava/lang/String;)V
    return-void
"""

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Never shows ads, and gives \"watch an ad\" rewards, such as an extra parking slot, at once",
) {
    compatibleWith(COMPATIBILITY_JAM_BUS)

    dependsOn(disableLicenseCheckPatch)

    execute {
        // Every ad is "loaded" at once, so the game always offers "watch an ad".
        PreloadFingerprint.method.addInstructions(0, REPORT_LOADED)
        PreloadWithExtraFingerprint.method.addInstructions(0, REPORT_LOADED)

        // Interstitial: report it closed at once. AdUtils does the same itself
        // when it has no adapter for the key, so the game carries on normally.
        ShowInterstitialFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                invoke-static {p0, v0}, $AD_JNI_HELPER->onNonRewardedAdClosedSafe(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )
        ShowBannerFingerprint.method.addInstructions(0, "return-void")
        ShowWithAlphaFingerprint.method.addInstructions(0, "return-void")

        // Rewarded: instead of showing the ad, send the game the callbacks a
        // fully watched ad sends: shown, displayed, reward earned, dismissed.
        // No ad network is involved, so this works with no adapter at all.
        // p0 = adapter key, p1:p2 = the rewarded lifecycle id.
        ShowRewardedFingerprint.method.addInstructions(
            0,
            """
                const-string v0, ""
                invoke-static {p0, v0}, $AD_JNI_HELPER->nativeOnAdShow(Ljava/lang/String;Ljava/lang/String;)V
                invoke-static {p0}, $AD_JNI_HELPER->nativeOnAdDisplayed(Ljava/lang/String;)V
                invoke-static {p0, p1, p2}, $AD_JNI_HELPER->nativeOnRewardedAdRewardEarned(Ljava/lang/String;J)V
                invoke-static {p0, p1, p2}, $AD_JNI_HELPER->nativeOnRewardedAdDismissed(Ljava/lang/String;J)V
                return-void
            """,
        )
    }
}
