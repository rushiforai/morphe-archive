package app.pvlang.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PRIME_VIDEO = Compatibility(
        name = "Prime Video",
        packageName = "com.amazon.avod.thirdpartyclient",
        // TODO: check the file type on APKMirror/UpToDown (APK vs APKM). The analysis was done on a single APK.
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00A8E1,
        targets = listOf(
            // The only version the analysis was done on.
            AppTarget(version = "3.0.481.1257"),
            // Version the user actually patches (APKMirror); the patch applies to it without errors (Morphe log 2026-11-27).
            // Without it, Morphe's "default settings" leaves the patch unchecked as incompatible.
            AppTarget(version = "3.0.481.1947")
        )
    )
}
