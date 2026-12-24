package semicoloncolonel.mobilestream.patches.att.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "myAT&T",
        packageName = "com.att.myWireless",
        description = "The myAT&T app.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x009FDB,
        targets = listOf(
            // No version code: predates the version code rule.
            AppTarget(version = "2026.10.2"),
            AppTarget("2026.11.1", versionCode = 46456),
            AppTarget("2026.11.2", versionCode = 46524),
            AppTarget("2026.10.1", versionCode = 46156),
        )
    )
}
