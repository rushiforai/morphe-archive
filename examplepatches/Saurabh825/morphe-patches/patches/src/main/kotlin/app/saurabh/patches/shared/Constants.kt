package app.saurabh.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BLABLACAR = Compatibility(
        name = "BlaBlaCar",
        packageName = "com.comuto",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(
                version = "6.42.0"
            )
        )
    )
    val COMPATIBILITY_FLIPKART = Compatibility(
        name = "Flipkart",
        packageName = "com.flipkart.android",
        // IMPORTANT: must match the file type you download (APKMirror lists Flipkart as a bundle
        // for some releases). Change to APKM / XAPK if Morphe Manager sends you to the wrong file.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2874F0,
        targets = listOf(
            // The exact version this was developed and tested against (versionCode 3251200).
            // Class names in this app are obfuscated and change between releases, so the
            // fingerprints may need a small update for other versions.
            AppTarget(version = "9.18")
        )
    )

    /** Package of the extension classes (extensions/extension/src/main/java/...). */
    const val EXTENSION_PACKAGE = "Lapp/saurabh/extension/flipkart"
    const val AD_FILTER_CLASS = "$EXTENSION_PACKAGE/AdFilter;"
    const val AD_FEATURES_CLASS = "$EXTENSION_PACKAGE/AdFeatures;"
    const val AD_SETTINGS_ACTIVITY = "app.saurabh.extension.flipkart.AdSettingsActivity"

}
