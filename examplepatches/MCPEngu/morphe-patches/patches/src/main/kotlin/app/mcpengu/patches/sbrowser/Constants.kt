package app.mcpengu.patches.sbrowser

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val SAMSUNG_BROWSER = Compatibility(
        name = "Samsung Browser",
        packageName = "com.sec.android.app.sbrowser",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B70E8,
        targets = listOf(
            AppTarget(
                version = "31.0.2.63"
            )
        )
    )
}
