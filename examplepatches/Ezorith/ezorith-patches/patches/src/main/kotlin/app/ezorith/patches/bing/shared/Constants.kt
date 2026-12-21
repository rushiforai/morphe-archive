package app.ezorith.patches.bing.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_BING = Compatibility(
        name = "Microsoft Bing",
        packageName = "com.microsoft.bing",
        // The Play Store install is a split bundle (base + arm64_v8a + xxhdpi).
        // Change this to match the download you patch: APK, APKM or XAPK.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x008373,
        targets = listOf(
            AppTarget(version = "34.7.441217022"),
        ),
    )
}
