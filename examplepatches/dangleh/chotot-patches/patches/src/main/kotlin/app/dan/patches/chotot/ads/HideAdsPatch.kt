package app.dan.patches.chotot.ads

import app.dan.patches.chotot.settings.SETTINGS_CLASS
import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google banner and interstitial ads from loading, hides their views, " +
        "and stops sponsored ad slots from being inserted into listing feeds. " +
        "Can be switched off in the 'Cài đặt patch' shortcut.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        // Banner views. BaseAdView.onMeasure() reserves the AdSize height even when nothing is
        // loaded, so the view is also hidden. Both methods have 2 free locals (v0, v1).
        listOf(BaseAdViewLoadAdFingerprint, AdManagerAdViewLoadAdFingerprint).forEach {
            it.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $SETTINGS_CLASS->hideAds()Z
                    move-result v0
                    if-eqz v0, :original
                    const/16 v0, 0x8
                    invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
                    return-void
                """,
                ExternalLabel("original", it.method.getInstruction(0)),
            )
        }

        // Loaders with at least one free local register.
        // AdLoader.loadAd(..) has no free register; it is only used by the in-feed
        // "ad delivery", which is gated below by isAdDeliveryAllowed.
        listOf(
            AdLoaderLoadAdsFingerprint,
            InterstitialAdLoadFingerprint,
            AdManagerInterstitialAdLoadFingerprint,
        ).forEach {
            it.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $SETTINGS_CLASS->hideAds()Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", it.method.getInstruction(0)),
            )
        }

        // In-feed ad slots: report "not allowed" so no placeholder is inserted.
        IsAdDeliveryAllowedFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SETTINGS_CLASS->hideAds()Z
                move-result v0
                if-eqz v0, :original
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("original", IsAdDeliveryAllowedFingerprint.method.getInstruction(0)),
        )
    }
}
