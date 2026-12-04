package app.template.patches.yarakids.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YARAKIDS
import app.template.patches.yarakids.BannerCtorFingerprint
import app.template.patches.yarakids.InterstitialLoaderFingerprint
import app.template.patches.yarakids.forceSubscribedReadTrue

/**
 * Works without Premium. The interstitial loader ends at once, so no ad is ever stored; the show
 * method is left alone: with no stored ad it still runs its navigation callback and then calls the
 * (now empty) loader, so screens keep opening. The banner constructor reads the subscribed flag
 * itself; only that read is forced, so the banner container stays gone and no banner loads (the
 * getter and the locked content are unchanged).
 *
 * The opt-in "watch an ad to unlock" rewarded-interstitial flow is left alone, and so is
 * MobileAds.initialize (and with it every other MobileAds static, rule 9): it is started by the
 * user, and a no-op initialize leaves that screen waiting forever with no callback.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes the banner and the ads between screens.",
) {
    compatibleWith(COMPATIBILITY_YARAKIDS)

    execute {
        InterstitialLoaderFingerprint.method.returnEarly()
        BannerCtorFingerprint.method.forceSubscribedReadTrue()
    }
}
