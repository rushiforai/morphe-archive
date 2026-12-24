package app.laftel.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Laftel (라프텔), `laftel.net.laftel`.
     *
     * - Patch targets: 3.126.0 (versionCode 4194493), the newest, and 3.124.0 (4194491), kept for
     *   devices below Android 12L and for the moment editor. Every patch must work on both.
     *   3.123.0 (4194490) is kept in `apks/` only to compare the previous code layout. Do not add it here.
     * - Add a new version as `isExperimental = true` first. Drop that flag after every fingerprint
     *   has been checked against it with `--validate` (see the `laftel-version-bump` skill).
     * - minSdk: 3.126.0 raised the app's minSdk from 24 to 32, above Morphe's minimum supported
     *   SDK 26, so it must be declared (AppTargetMinSdkCheck uses max(declared, 26)). For 3.124.0
     *   declaring 24 would add nothing.
     */
    val COMPATIBILITY_LAFTEL = laftel(
        AppTarget(version = "3.126.0", minSdk = 32),
        AppTarget(version = "3.124.0"),
    )

    /**
     * For patches of the moment editor (모먼트 만들기), which Laftel removed in 3.126.0. The extension
     * makes the same distinction at run time (AppFeatures.hasMoments).
     */
    val COMPATIBILITY_LAFTEL_WITH_MOMENTS = laftel(AppTarget(version = "3.124.0"))

    private fun laftel(vararg targets: AppTarget) = Compatibility(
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
        // identical for 3.123.0, 3.124.0 and 3.126.0). Re-check it with `scripts/analysis/apkinfo.py`.
        signatures = setOf("8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990"),
        targets = targets.toList(),
    )
}
