// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.ads.disableads

import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.method
import app.reseam.patch.patch

private const val MOBILE_ADS_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

// Every ad path asks this: SDK setup, banners, feed and gallery ads, the consent form and the "Remove ads" offers.
// So do Purchases and bug reports, which then say ads are removed.
private val adsEnabled = method("Sync ads preference read") {
    params("android.content.Context")
    returns(Type.Boolean)
    flags(AccessFlags.STATIC)
    strings("ADS ENABLED ID: ", "SyncIapHelper")
}

val disableAds = patch(SyncPatchStrings.disableAds) {
    description(SyncPatchStrings.disableAdsDescription)
    compatibleWith(syncForReddit)

    execute {
        adsEnabled.method
        manifest.edit {
            findByTag("provider").single { it["android:name"] == MOBILE_ADS_PROVIDER }
                .setBool("android:enabled", false)
        }
        adsEnabled.alwaysReturn(false)
    }
}
