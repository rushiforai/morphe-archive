package semicoloncolonel.mobilestream.patches.kcl.links

import semicoloncolonel.mobilestream.patches.kcl.shared.Constants
import semicoloncolonel.mobilestream.patches.kcl.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.links.stripAffiliateLinksPatch

// ─────────────────────────────────────────────────────────────────────────────
// Krazy Coupon Lady 2026.36.0 — Strip affiliate links.
//
// Tapping a deal opens the retailer's page in a Custom Tab or the browser,
// which leaves the app through startActivity. The shared cleaner drops the
// affiliate tags and tracking parameters it recognizes there, and cleans links
// that are shared or copied from the app the same way. The deal itself is
// unchanged: the cleaner only removes known attribution parameters and opens
// the same URL, so it never touches a coupon, price, or the store page.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val stripAffiliateLinksPatch = stripAffiliateLinksPatch(
    Constants.COMPATIBILITY,
    description = "Opens each deal at the store's own page, without affiliate tags or click tracking.",
    dependencies = setOf(requireNativeLibsPatch),
)
