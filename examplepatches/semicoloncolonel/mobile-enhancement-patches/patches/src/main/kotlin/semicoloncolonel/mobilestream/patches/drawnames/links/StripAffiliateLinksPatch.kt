package semicoloncolonel.mobilestream.patches.drawnames.links

import semicoloncolonel.mobilestream.patches.drawnames.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.links.stripAffiliateLinksPatch

// ─────────────────────────────────────────────────────────────────────────────
// DrawNames 1.81.24 — Strip affiliate links.
//
// DrawNames earns a commission on the gifts it links to, and says so in the
// app. The tag is added by its server, not by the app, in two redirects named
// by api/gift-finder/get-czconfig:
//
//   www.drawnames.com/Redirect/ToExternal/?...&uri=<store URL>
//       302 to the store URL with tag=drawnacom-... added. The shared cleaner
//       reads the uri parameter, so DrawNames is never asked.
//   gf-details.drawnames.com/api/GiftDetail?...&id=amz_<ASIN>&source=go
//       302 to amazon.com/dp/<ASIN> with tag, linkCode, and dn_platform. The
//       URL does not name the store, so the cleaner reads that one redirect
//       and then drops the parameters.
//
// url_launcher opens both through startActivity or a Custom Tab, which the
// shared patch routes through the cleaner.
// ─────────────────────────────────────────────────────────────────────────────

@Suppress("unused")
val stripAffiliateLinksPatch = stripAffiliateLinksPatch(
    Constants.COMPATIBILITY,
    description = "Opens gift links at the store's own page, without DrawNames' affiliate tag.",
)
