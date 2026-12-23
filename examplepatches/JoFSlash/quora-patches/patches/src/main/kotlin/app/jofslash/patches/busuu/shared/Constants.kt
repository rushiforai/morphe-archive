package app.jofslash.patches.busuu.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.busuu.android.enc"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "bac33adcd45f3b7477a64b8e4b4f1800cc4c1b7e"

    val COMPATIBILITY_BUSUU = Compatibility(
        name = "Busuu",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x116EEE,
        targets = listOf(
            AppTarget(version = "32.53.0(1835651)"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
