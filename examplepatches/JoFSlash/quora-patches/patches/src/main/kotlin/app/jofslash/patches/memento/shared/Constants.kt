package app.jofslash.patches.memento.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.luckydroid.droidbase"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "b27b06ed835c43d515cfa5881cc557ed3df259c2"

    val COMPATIBILITY_MEMENTO = Compatibility(
        name = "Memento Database",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2E7D32,
        targets = listOf(
            AppTarget(version = "6.0.1"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
