package app.quetta.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "net.quetta.browser.official"

    val COMPATIBILITY_QUETTA = Compatibility(
        name = "Quetta Browser",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE8454F,
        targets = listOf(
            AppTarget(
                version = "2.2.8",
                minSdk = 29,
            ),
        )
    )
}
