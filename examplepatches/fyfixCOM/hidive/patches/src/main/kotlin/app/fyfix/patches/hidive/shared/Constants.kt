package app.fyfix.patches.hidive.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_HIDIVE = Compatibility(
        name = "HIDIVE",
        packageName = "com.hidive.android",
        // HIDIVE is published as an Android App Bundle, so APKMirror and
        // UpToDown list it as an APKM bundle and not as a single APK.
        apkFileType = ApkFileType.APKM,
        // Cyan accent of the launcher icon.
        appIconColor = 0x5FE0FC,
        targets = listOf(
            // Version the patches were developed and verified against.
            AppTarget(
                version = "12.6.0",
            ),
            // Any other version. Every hook targets a library class that is
            // not obfuscated, so the fingerprints normally keep matching,
            // but this is untested.
            AppTarget(
                version = null,
                isExperimental = true,
            ),
        ),
    )
}
