package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GOOGLE_KEEP = Compatibility(
        name = "Keep Notes",
        packageName = "com.google.android.keep",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFBBC04,
        targets = listOf(
            AppTarget(
                version = "5.26.501.02.90"
            )
        )
    )

    val COMPATIBILITY_QUICK_IPTV = Compatibility(
        name = "Quick IPTV Player",
        packageName = "com.pappuraj.quickiptvplayer",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "2.4"
            )
        )
    )

    val COMPATIBILITY_PIXEL_CAMERA = Compatibility(
        name = "Pixel Camera",
        packageName = "com.google.android.GoogleCamera",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(
                version = "10.4.117.936816638.14"
            )
        )
    )

    val COMPATIBILITY_NUTRACHECK = Compatibility(
        name = "Nutracheck",
        packageName = "com.nutratech.app.android",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "14.6.0"
            )
        )
    )
}
