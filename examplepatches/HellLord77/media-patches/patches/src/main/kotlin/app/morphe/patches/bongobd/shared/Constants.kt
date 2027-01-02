package app.morphe.patches.bongobd.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_BONGO =
        Compatibility(
            packageName = "com.bongo.bongobd",
            name = "Bongo",
            apkFileType = ApkFileType.APKS,
            appIconColor = 0xBF0615,
            signatures = setOf("29ccbd820d40b90e7ab5206b20bcafa538508f842d21890aca39df9ee5aec9c6"),
            targets = listOf(AppTarget(version = "6.12.5", versionCode = 210061205, minSdk = 21)),
        )
}
