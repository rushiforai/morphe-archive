package app.jofslash.patches.mimo.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.getmimo"

    /** SHA-1 of the certificate the official app is signed with. */
    const val SIGNATURE = "93d53764c40aeb53e09a306d01d74dff11412021"

    val COMPATIBILITY_MIMO = Compatibility(
        name = "Mimo",
        packageName = PACKAGE_NAME,
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x6B4EFF,
        targets = listOf(
            AppTarget(version = "9.42"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
