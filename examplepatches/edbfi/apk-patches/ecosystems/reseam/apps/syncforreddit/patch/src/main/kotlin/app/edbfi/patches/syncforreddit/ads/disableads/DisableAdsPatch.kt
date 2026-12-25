// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.ads.disableads

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.target
import app.edbfi.patches.syncforreddit.SyncPatchStrings
import app.edbfi.patches.syncforreddit.syncForReddit
import app.reseam.patch.alwaysReturn
import app.reseam.patch.patch

private const val MOBILE_ADS_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

val disableAds = patch(SyncPatchStrings.disableads) {
    description(SyncPatchStrings.disableadsDescription)
    compatibleWith(syncForReddit)

    execute {
        manifest.edit {
            findByTag("provider").single { it["android:name"] == MOBILE_ADS_PROVIDER }
                .setBool("android:enabled", false)
        }
        SyncMembers.SHOWS_ADS.target().alwaysReturn(false)
    }
}
