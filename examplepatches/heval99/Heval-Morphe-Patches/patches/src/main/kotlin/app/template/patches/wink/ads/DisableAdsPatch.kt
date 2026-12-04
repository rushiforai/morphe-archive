package app.template.patches.wink.ads

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_WINK
import app.template.patches.shared.misc.ads.GMA_LOAD_HOOKS
import app.template.patches.shared.misc.ads.MAX_LOAD_SHOW_HOOKS
import app.template.patches.shared.misc.ads.hideMaxAdView
import app.template.patches.shared.misc.ads.neuterAdHooks
import app.template.patches.shared.misc.ads.neutraliseMobileAdsStatics

/**
 * Wink serves ads through Google Mobile Ads and AppLovin MAX mediation. Every public GMA
 * load entry point and every MAX load/show entry point returns at once, and MaxAdView stays GONE
 * so an unfilled banner leaves no empty strip. The app's own com.meitu.business.ads wrappers stay
 * in place; they simply never receive a filled ad.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Stops Google Mobile Ads and AppLovin MAX from loading or showing ads.",
) {
    compatibleWith(COMPATIBILITY_WINK)

    execute {
        neutraliseMobileAdsStatics("initialize")
        neuterAdHooks(GMA_LOAD_HOOKS)
        neuterAdHooks(MAX_LOAD_SHOW_HOOKS)
        hideMaxAdView()
    }
}
