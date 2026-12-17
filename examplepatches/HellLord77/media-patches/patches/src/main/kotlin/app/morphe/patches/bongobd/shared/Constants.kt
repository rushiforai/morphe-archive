package app.morphe.patches.bongobd.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BONGO =
        Compatibility(
            packageName = "com.bongo.bongobd",
            name = "Bongo",
            apkFileType = ApkFileType.APKM,
            appIconColor = 0xD92534,
            signatures = setOf("29ccbd820d40b90e7ab5206b20bcafa538508f842d21890aca39df9ee5aec9c6"),
            targets = listOf(AppTarget(version = "6.12.4", versionCode = 210061204, minSdk = 21)),
        )
}
