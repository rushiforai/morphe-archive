package app.template.patches.moonreader.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MOONREADER
import app.template.patches.shared.addInstructionsChecked

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads."
) {
    compatibleWith(COMPATIBILITY_MOONREADER)

    execute {
        // 1. The single ad gate every ad path consults (constructor, interstitial,
        // exit and rewarded). Forcing it true makes the ad layer never initialize.
        DisableAdsFingerprint.method.returnEarly(true)

        // 2. The ad SDK's launch provider only attaches itself: no app-id check and no
        // app-measurement thread at process start. MobileAds.initialize is untouched (its only
        // caller, MrAd.loadAds, sits behind the gate of step 1).
        MobileAdsInitProviderAttachInfoFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-super { p0, p1, p2 }, Landroid/content/ContentProvider;->attachInfo(Landroid/content/Context;Landroid/content/pm/ProviderInfo;)V
                return-void
            """,
        )
    }
}
