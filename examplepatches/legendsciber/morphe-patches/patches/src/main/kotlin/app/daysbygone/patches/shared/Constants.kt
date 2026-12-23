package app.daysbygone.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val DAYSBYGONE_PACKAGE_NAME = "com.frivolition.daysbygone"
    const val DAYSBYGONE_VERSION_NAME = "2.11.1"
    const val DAYSBYGONE_VERSION_CODE = 1093

    val COMPATIBILITY_DAYSBYGONE = Compatibility(
        name = "Days Bygone",
        packageName = DAYSBYGONE_PACKAGE_NAME,
        appIconColor = 0x4A6FA5,
        targets = listOf(
            AppTarget(version = DAYSBYGONE_VERSION_NAME)
        )
    )
}
