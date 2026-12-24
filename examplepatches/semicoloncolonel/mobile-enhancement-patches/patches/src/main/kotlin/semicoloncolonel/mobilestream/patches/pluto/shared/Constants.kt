package semicoloncolonel.mobilestream.patches.pluto.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Pluto TV",
        packageName = "tv.pluto.android",
        description = "The Pluto TV app for phones. Phone builds have version codes that start with 4.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xB8B004,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget("17.5.0"),
            // No version code: predates the version code rule.
            AppTarget("17.4.0"),
            // No version code: predates the version code rule.
            AppTarget("17.3.0"),
        )
    )
}
