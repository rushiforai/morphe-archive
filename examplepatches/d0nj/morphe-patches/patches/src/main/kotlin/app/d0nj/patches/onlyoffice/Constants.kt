package app.d0nj.patches.onlyoffice

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_ONLYOFFICE = Compatibility(
        packageName = "com.onlyoffice.documents",
        name = "ONLYOFFICE Documents",
        appIconColor = 0xE53935,
        targets = listOf(AppTarget(version = "10.0.0")),
    )
}
