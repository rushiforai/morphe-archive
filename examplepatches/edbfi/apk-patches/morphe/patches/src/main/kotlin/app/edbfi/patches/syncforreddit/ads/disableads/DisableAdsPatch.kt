// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.ads.disableads

import app.edbfi.patches.shared.disableProvider
import app.edbfi.patches.shared.provider
import app.edbfi.patches.shared.returnEarlyEdit
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

// The Google Mobile Ads SDK's manifest provider starts the SDK at process start, before any check Sync makes. The SDK
// keeps the class name: the manifest names it.
private const val ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

@Suppress("unused")
val disableAdsPatch =
    patch(
        name = "Disable ads",
        description = "Removes ads and the ad consent form, and keeps the ad SDKs from starting.",
        default = true,
    ) {
        compatibleWith(SYNC_FOR_REDDIT)

        execute {
            // Every ad path checks this method: SDK setup, banners, feed and gallery ads, the consent form and the
            // "Remove ads" offers. So do Purchases and bug reports, which then say ads are removed.
            val adsEnabled = AdsEnabledFingerprint.matchSingle().method.returnEarlyEdit(false)
            document("AndroidManifest.xml").use { manifest ->
                val adsInitProvider = manifest.provider(ADS_INIT_PROVIDER)

                adsEnabled.apply()
                adsInitProvider.disableProvider()
            }
        }
    }
