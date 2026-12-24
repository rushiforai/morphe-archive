package semicoloncolonel.mobilestream.patches.groupon.links

import semicoloncolonel.mobilestream.patches.groupon.shared.Constants
import semicoloncolonel.mobilestream.patches.groupon.shared.requireNativeLibsPatch
import semicoloncolonel.mobilestream.patches.shared.links.stripAffiliateLinksPatch

@Suppress("unused")
val stripAffiliateLinksPatch = stripAffiliateLinksPatch(
    Constants.COMPATIBILITY,
    description = "Opens each deal and merchant link without affiliate tags or click tracking, and cleans a deal " +
        "link before it is shared or copied.",
    // Groupon keeps its native libraries only in the arm64 split, so refuse a
    // base-only input the whole app cannot run from.
    dependencies = setOf(requireNativeLibsPatch),
)
