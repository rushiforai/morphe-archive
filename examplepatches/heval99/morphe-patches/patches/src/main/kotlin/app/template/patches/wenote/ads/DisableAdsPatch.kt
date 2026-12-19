package app.template.patches.wenote.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_WENOTE

@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes all ads.",
) {
    compatibleWith(COMPATIBILITY_WENOTE)

    execute {
        // The "should display ad" gate answers false, so the banner, native and interstitial ads on
        // the main screen are never loaded or shown. The opt-in "watch an ad" free trial in the shop
        // does not ask this gate and is left alone, and so is MobileAds initialisation: it runs lazily
        // right before an ad load, which now only that user-started rewarded flow does.
        ShouldDisplayAdFingerprint.method.returnEarly(false)
    }
}
