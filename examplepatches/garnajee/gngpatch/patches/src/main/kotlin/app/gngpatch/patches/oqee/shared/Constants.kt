package app.gngpatch.patches.oqee.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_OQEE = Compatibility(
        name = "Free TV", // Launcher name of the app, formerly OQEE.
        packageName = "net.oqee.androidmobile",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x220613,
        // apksigner verify --print-certs: CN=Oqee, O=TRAX, L=Paris, C=FR
        signatures = setOf("11051045bf84f7bca3b66251e4d62d1e66caa46d86e3cc6258a3e8d2cba708e9"),
        targets = listOf(
            AppTarget(version = "3.19.0"),
        ),
    )
}
