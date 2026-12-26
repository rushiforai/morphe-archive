/*
 * Ported from JoFSlash/morphe-patches (https://github.com/JoFSlash/morphe-patches),
 * GPLv3, and re-resolved for IMDb 9.3.8.109380300.
 */

package dev.hyzor.patches.imdb.permissions

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.imdb.shared.Constants.IMDB
import dev.hyzor.patches.imdb.shared.removeNamed
import dev.hyzor.patches.shared.gms.GMS_CORE_PACKAGE
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch

/**
 * Removes the manifest permissions that only serve advertising and tracking: the advertising
 * ID, Android's ad-services APIs (ad ID, attribution and topics), the Play install referrer,
 * phone-state identifiers and Amazon's metrics collection. With *Hide ads* and *Block tracking*
 * on, nothing in the app uses them; the core browse/search permissions stay.
 */
@Suppress("unused")
val removeUnneededPermissionsPatch = patch(
    name = "Remove unneeded permissions",
    description = "Removes the permissions that only serve advertising and tracking: the advertising ID, " +
        "Android's ad services (ad ID, attribution and topics), the Play install referrer, the phone-state " +
        "read and Amazon's metrics collection. With the ad and tracking patches on, nothing in the app uses them.",
    default = true,
) {
    compatibleWith(IMDB)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.removeNamed(
                "uses-permission",
                setOf(
                    // The advertising ID and Android's ad-services APIs: ads and attribution only.
                    "com.google.android.gms.permission.AD_ID",
                    // The same, as GmsCore support renames it when it runs first.
                    "$GMS_CORE_PACKAGE.permission.AD_ID",
                    "android.permission.ACCESS_ADSERVICES_AD_ID",
                    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                    "android.permission.ACCESS_ADSERVICES_TOPICS",
                    // Where the install came from: install-attribution trackers only.
                    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                    // Device/phone identifiers; the core browse and search don't need them.
                    "android.permission.READ_PHONE_STATE",
                    // Amazon's metrics collection.
                    "amazon.permission.COLLECT_METRICS",
                ),
            )
        }
    }
}
