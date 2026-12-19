package app.voidcaller.patches.shared

import app.morphe.patcher.patch.*

object Constants {
    const val PACKAGE = "com.voidware.voidcaller"

    val COMPATIBILITY_VOIDCALLER = Compatibility(
        name = "Voidcaller",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5E4AE3,
        targets = listOf(
            AppTarget(version = "3.2.0.151226"),
            AppTarget(version = "3.1.1.031226"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
