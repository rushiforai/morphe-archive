package patches.uptcl

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val COMPATIBILITY_UPTCL = Compatibility(
    name = "UPTCL",
    packageName = "com.ufoneselfcare",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x7E32BA,
    signatures = emptySet(),
    targets = listOf(
        AppTarget(
            version = "11.0.41",
            minSdk = 23,
        ),
    ),
)
