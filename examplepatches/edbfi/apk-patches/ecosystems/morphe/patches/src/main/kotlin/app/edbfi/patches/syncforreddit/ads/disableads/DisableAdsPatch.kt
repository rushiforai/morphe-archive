// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.ads.disableads

import app.edbfi.behaviour.syncforreddit.app.SyncMembers
import app.edbfi.patches.shared.alwaysReturn
import app.edbfi.patches.shared.catalogPatch
import app.edbfi.patches.shared.disableProvider
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.provider
import app.edbfi.patches.syncforreddit.Catalog
import app.edbfi.patches.syncforreddit.SYNC_FOR_REDDIT
import app.morphe.patcher.patch.document

// The Google Mobile Ads SDK's manifest provider starts the SDK at process start, before any check Sync makes. The SDK
// keeps the class name: the manifest names it.
private const val ADS_INIT_PROVIDER = "com.google.android.gms.ads.MobileAdsInitProvider"

@Suppress("unused")
val disableAdsPatch =
    catalogPatch(Catalog.DISABLEADS) {
        compatibleWith(SYNC_FOR_REDDIT)

        execute {
            SyncMembers.SHOWS_ADS.mutable().alwaysReturn(false)
            document("AndroidManifest.xml").use { it.provider(ADS_INIT_PROVIDER).disableProvider() }
        }
    }
