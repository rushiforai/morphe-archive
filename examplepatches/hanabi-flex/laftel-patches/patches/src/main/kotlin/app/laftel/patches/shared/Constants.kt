package app.laftel.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Laftel (라프텔), `laftel.net.laftel`.
     *
     * - Patch target: 3.124.0 (versionCode 4194491), the version these patches are developed against.
     *   3.123.0 (4194490) is kept in `apks/` only to compare the previous code layout. Do not add it here.
     * - Add a new version as `isExperimental = true` first. Drop that flag after every fingerprint
     *   has been checked against it with `--validate` (see the `laftel-version-bump` skill).
     * - minSdk is not declared: the app's minSdk 24 is below Morphe's minimum supported SDK 26,
     *   so declaring it adds nothing (AppTargetMinSdkCheck uses max(declared, 26)).
     */
    val COMPATIBILITY_LAFTEL = Compatibility(
        // App name as it appears in the Android launcher (@string/app_name).
        name = "라프텔",
        packageName = "laftel.net.laftel",
        // The app is only distributed as split APKs. Morphe merges .apks/.apkm/.xapk itself.
        // The non-_REQUIRED value is only a hint for Manager's download redirect. APKMirror does
        // not host this package (it hosts net.laftel.global), so the redirect will not find it anyway.
        apkFileType = ApkFileType.APKS,
        // Primary (purple) color of the launcher icon. Must be 0xRRGGBB without an alpha byte.
        appIconColor = 0x816BFF,
        // SHA-256 of the original signing certificate (APK Signature Scheme v2/v3 of base.apk,
        // identical for 3.123.0 and 3.124.0). Re-check it with `scripts/analysis/apkinfo.py`.
        signatures = setOf("8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990"),
        targets = listOf(
            AppTarget(version = "3.124.0"),
        ),
    )
}
