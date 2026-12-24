package semicoloncolonel.mobilestream.patches.groupon.ads

import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.groupon.shared.Constants
import semicoloncolonel.mobilestream.patches.groupon.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.misc.HERMES_BUNDLE
import semicoloncolonel.mobilestream.patches.shared.misc.HermesBundle
import semicoloncolonel.mobilestream.patches.shared.misc.disableExpoUpdatesPatch

// ─────────────────────────────────────────────────────────────────────────────
// Hide sponsored deals.
//
// Groupon's home screen carries a carousel of paid, sponsored deals, drawn by
// the HomepageSponsoredDealsCarousel component in the Hermes bundle. That
// component now renders nothing, so the sponsored carousel is gone. The
// ordinary deal listings are untouched.
//
// Expo updates are turned off so that the patched bundle stays in use
// (DisableExpoUpdatesPatch).
// ─────────────────────────────────────────────────────────────────────────────

private val hideSponsoredInBundlePatch = rawResourcePatch {
    execute {
        val file = get(HERMES_BUNDLE)
        val bundle = HermesBundle(file.readBytes())
        bundle.returnAtStart("HomepageSponsoredDealsCarousel", HermesBundle.Value.NULL)
        file.writeBytes(bundle.toByteArray())
    }
}

@Suppress("unused")
val hideSponsoredDealsPatch = resourcePatch(
    name = "Hide sponsored deals",
    description = "Removes the sponsored deals carousel from the home screen.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(requireNativeLibsPatch, hideSponsoredInBundlePatch, disableExpoUpdatesPatch)
}
