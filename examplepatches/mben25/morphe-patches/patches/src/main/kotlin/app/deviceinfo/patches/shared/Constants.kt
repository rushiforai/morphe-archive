package app.deviceinfo.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Verified against 3.4.5.2 (`apps/deviceinfo/3.4.5.2.apk`, merged from the apkm), the decompiled `apps/deviceinfo/3.4.4.7/3.4.4.7.apk` (versionCode 346,
     * merged from the xapk) and `apps/deviceinfo/dinfo.3.4.4.0.apk` (versionCode 336).
     */
    val COMPATIBILITY_DEVICEINFO = Compatibility(
        name = "DeviceInfo",
        packageName = "com.ytheekshana.deviceinfo",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1976D2,
        targets = listOf(
            AppTarget(version = "3.4.5.2"),
            AppTarget(version = "3.4.4.7"),
            AppTarget(version = "3.4.4.0"),
        ),
    )
}
