package app.journal.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_JOURNAL = Compatibility(
        name = "Journal",
        packageName = "com.isaakhanimann.journal",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF1A1A,
        targets = listOf(
            AppTarget(
                version = "18.2",
                minSdk = 32
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
