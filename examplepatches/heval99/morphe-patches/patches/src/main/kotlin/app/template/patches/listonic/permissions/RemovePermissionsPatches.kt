// Based on JoFSlash/morphe-patches (GPL-3.0), https://github.com/JoFSlash/morphe-patches:
// patches/src/main/kotlin/app/jofslash/patches/listonic/permissions/RemovePermissionsPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: shorter permission list, location access is a separate
// patch.

package app.template.patches.listonic.permissions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_LISTONIC
import org.w3c.dom.Element

// Permissions only the ad and attribution SDKs use: the advertising id, Android's ad-services APIs,
// the Play install referrer, phone state (device data for ad networks), the MSA advertising ids of
// Asus and Freeme phones and Amazon ads' Private Access Token attestation.
internal val UNNEEDED_PERMISSIONS = listOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "android.permission.READ_PHONE_STATE",
    "android.permission.READ_BASIC_PHONE_STATE",
    "com.asus.msa.SupplementaryDID.ACCESS",
    "freemme.permission.msa",
    "com.amazon.privacypass.ATTEST",
)

internal val LOCATION_PERMISSIONS = listOf(
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
)

/** Removes every uses-permission(-sdk-23) entry named in [names]; each name must be there at least once. */
private fun org.w3c.dom.Document.removePermissions(patch: String, names: List<String>) {
    val found = mutableSetOf<String>()
    for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
        val list = getElementsByTagName(tag)
        (0 until list.length).map { list.item(it) as Element }
            .filter { it.getAttribute("android:name") in names }
            .forEach { element ->
                found += element.getAttribute("android:name")
                element.parentNode.removeChild(element)
            }
    }
    val missing = names - found
    if (missing.isNotEmpty()) throw PatchException("$patch: not in the manifest: $missing")
}

// Off by default: the patch re-encodes the resource table, and the ad and telemetry patches already
// keep these permissions unused.
@Suppress("unused")
val removeUnneededPermissionsPatch = resourcePatch(
    name = "Remove unneeded permissions",
    description = "Removes the advertising, ad attribution and phone state permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        document("AndroidManifest.xml").use { it.removePermissions("Remove unneeded permissions", UNNEEDED_PERMISSIONS) }
    }
}

@Suppress("unused")
val removeLocationAccessPatch = resourcePatch(
    name = "Remove location access",
    description = "Removes the location permissions; nearby shops and offers stop using your location.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // Declared twice: uses-permission and uses-permission-sdk-23.
        document("AndroidManifest.xml").use { it.removePermissions("Remove location access", LOCATION_PERMISSIONS) }
    }
}
