package app.bensonheimer.patches.fully

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val fully = Compatibility(
    name = "Fully Kiosk Browser",
    packageName = "de.ozerov.fully",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1565C0,
    signatures = setOf("bf9a9e13ed7140af7258dcacded0379776050b0b8d4305b34a825f1de5d0e362"),
    targets = listOf(AppTarget(version = "62"))
)
