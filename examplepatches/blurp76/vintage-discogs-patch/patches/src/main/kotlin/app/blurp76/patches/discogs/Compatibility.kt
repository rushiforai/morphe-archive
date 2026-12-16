package app.blurp76.patches.discogs

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val discogsCompatibility = Compatibility(
    name = "Discogs",
    packageName = "com.discogs.app",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x333333,
    targets = listOf(
        AppTarget(
            version = "2.39.8",
            versionCodes = emptyMap(),
        ),
    ),
)

