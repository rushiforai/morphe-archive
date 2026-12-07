package app.fyfix.patches.moviebox.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

val MOVIEBOX_COMPATIBILITY = Compatibility(
    name = "MovieBox",
    packageName = "com.community.oneroom",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x30E66D,
    signatures = setOf(
        "03d4b741632d136bc23e2de4c6adcdb7712f1980b619c183221801730bbd0410",
    ),
    targets = listOf(
        AppTarget(version = "4.0.04.1127.03", versionCode = 50020139, minSdk = 29),
        AppTarget(version = "4.0.03.1020.03", versionCode = 50020133, minSdk = 29),
    ),
)
