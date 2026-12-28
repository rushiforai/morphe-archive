package app.template.patches.opera.manifest

import app.template.patches.patchLog
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.opera.OPERA_BETA_COMPATIBILITY
import app.template.patches.opera.OPERA_COMPATIBILITY
import app.template.patches.opera.OPERA_DIRECT_COMPATIBILITY
import app.template.patches.opera.OPERA_GX_COMPATIBILITY
import app.template.patches.opera.OPERA_GX_DIRECT_COMPATIBILITY
import app.template.patches.opera.MINI_PERMISSIONS_AND_MEASUREMENT

/**
 * Strips ad-profiling and tracking permissions from AndroidManifest.xml, in
 * the spirit of the permission hygiene that modded Opera builds perform
 * (verified against the ANiK555 Opera Mini mod, which drops exactly these
 * permission families — Google Privacy Sandbox `ACCESS_ADSERVICES_*`, the
 * Google Advertising ID, Play install-referrer attribution, basic phone
 * state and vendor store junk).
 *
 * Removed (only when declared; each declared match is removed):
 *
 *  - `ACCESS_ADSERVICES_AD_ID` / `ACCESS_ADSERVICES_ATTRIBUTION` /
 *    `ACCESS_ADSERVICES_TOPICS` — Android 14 Privacy Sandbox profiling
 *    (Topics API, ad attribution). Only ad SDKs call these APIs, and
 *    "Disable ad modules" already prevents those from loading.
 *  - `com.google.android.gms.permission.AD_ID` — hands the Google
 *    Advertising ID (GAID) to any SDK that asks; pure ad profiling.
 *  - `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`
 *    — Play Store campaign/install attribution (marketing), no user feature.
 *  - `android.permission.READ_BASIC_PHONE_STATE` — SIM/carrier state; a
 *    browser has no need for it, and apps must already tolerate the runtime
 *    permission being denied.
 *  - `com.huawei.appmarket.service.commondata.permission.GET_COMMON_DATA` —
 *    Huawei AppGallery telemetry shim.
 *
 * Additionally the `android.adservices.AD_SERVICES_CONFIG` manifest
 * <property> (an enrollment-IDs file for the Privacy Sandbox APIs) is
 * removed when present. The Mini pilot is limited to ad-related declarations:
 * preserve carrier/phone-state and vendor-store permissions until validated.
 *
 * Runtime tolerance of removed declarations must be tested per variant. The
 * patch uses remove-if-present semantics and fails when nothing was removed.
 *
 * Note the tag variants: permissions may be declared as `<uses-permission>`
 * or `<uses-permission-sdk-23>`, and attribute names may surface with or
 * without the bound `android:` namespace prefix depending on how ARSCLib
 * decoded the document — both spellings are checked.
 */
@Suppress("unused")
val operaRemoveAdTrackingPermissionsPatch = resourcePatch(
    name = "Remove ad & tracking permissions",
    description = "Drops ad-profiling and tracking permissions from the manifest: " +
        "Privacy Sandbox (ACCESS_ADSERVICES_*), Google Advertising ID, Play " +
        "install-referrer attribution, basic phone state and Huawei store junk (except the Opera Mini privacy pilot).",
    default = true,
) {
    compatibleWith(
        OPERA_COMPATIBILITY,
        OPERA_DIRECT_COMPATIBILITY,
        OPERA_BETA_COMPATIBILITY,
        OPERA_GX_COMPATIBILITY,
        OPERA_GX_DIRECT_COMPATIBILITY,
        MINI_PERMISSIONS_AND_MEASUREMENT,
    )

    execute {
        document("AndroidManifest.xml").use { document ->
            val removedNames = removeTrackingManifestEntries(document)
            if (removedNames.isEmpty()) {
                throw PatchException(
                    "No ad/tracking permissions found in AndroidManifest.xml. " +
                        "Is this an unsupported Opera variant?",
                )
            }
            patchLog.info(
                "Opera permissions: removed ${removedNames.size} manifest entr(ies): " +
                    removedNames.joinToString(", "),
            )
        }
    }
}
