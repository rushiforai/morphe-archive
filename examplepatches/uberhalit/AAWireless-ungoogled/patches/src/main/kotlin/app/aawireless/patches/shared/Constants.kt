package app.aawireless.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_AAWIRELESS = Compatibility(
        name = "AAWireless",
        packageName = "app.aawireless",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x7050C8,
        targets = listOf(
            AppTarget(
                version = "8.11.2858",
                minSdk = 32
            )
        )
    )
}
