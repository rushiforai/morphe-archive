package app.funprint.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val FUNPRINT_COMPATIBILITY = Compatibility(
    name = "Fun Print",
    packageName = "com.fun.mxw",
    description = "Stampante termica Bluetooth. Le patch sono state ricavate dalla 8.10.01 e dichiarano anche la 8.12.01, da provare.",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xE53935,
    // Play app signing certificate of 8.10.01. Rejects a rebuilt APK that is not the original.
    signatures = setOf("cc0906adfe0a98429eb86993ae94103b0fc1ef9eb5b57000fdc2c5ae7ea70018"),
    targets = listOf(
        AppTarget(
            version = "8.12.01",
            description = "Ultima versione. Le patch sono state verificate sulla 8.10.01: se un punto è cambiato, il log dice quale.",
        ),
        AppTarget(version = "8.10.01"),
        AppTarget(
            version = null,
            isExperimental = true,
            description = "Qualsiasi altra versione. Se una patch non trova più il punto giusto, il log dice quale.",
        ),
    ),
)
