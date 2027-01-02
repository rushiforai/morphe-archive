package app.morphe.patches.iscreen.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ISCREEN =
        Compatibility(
            packageName = "com.rockstreamer.iscreen",
            name = "IScreen",
            apkFileType = ApkFileType.APKS,
            appIconColor = 0xF22E3E,
            signatures = setOf("55c2444d7e72a523828866ecf6188b95022f61c40117c52f7fbec00ad509dad6"),
            targets = listOf(AppTarget(version = "2.2.61", versionCode = 323, minSdk = 29)),
        )
}
