package app.dutchpharaoh.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val GEARSLIP_PACKAGE = "app.seb3thehacker.gearslip"

    val COMPATIBILITY_GEARSLIP = Compatibility(
        name = "Gearslip",
        packageName = GEARSLIP_PACKAGE,
        // Gearslip is published as a single universal APK on GitHub.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1F1F1F,
        targets = listOf(
            AppTarget(
                version = "0.5.4-alpha",
            ),
        ),
    )

    /** The patch also changes native code (libgoogle3.so, arm64-v8a only), so another version needs a check first. */
    val COMPATIBILITY_MAPS = Compatibility(
        name = "Google Maps",
        packageName = "com.google.android.apps.maps",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x34A853,
        targets = listOf(
            AppTarget(version = "26.47.00.1022347503"),
        ),
    )

    val COMPATIBILITY_SOFASCORE = Compatibility(
        name = "Sofascore",
        packageName = "com.sofascore.results",
        // APKMirror only offers these versions as bundles (.apkm).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x374DF5,
        targets = listOf(
            AppTarget(version = "26.11.23"),
        ),
    )

    /**
     * The extension uses obfuscated Waze names that were checked against 5.27.4.900 only.
     * Re-check them (see the "Obfuscated names" regions in the extension) before adding another version.
     */
    val COMPATIBILITY_WAZE = Compatibility(
        name = "Waze",
        packageName = "com.waze",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x33CCFF,
        targets = listOf(
            AppTarget(version = "5.27.4.900"),
        ),
    )
}
