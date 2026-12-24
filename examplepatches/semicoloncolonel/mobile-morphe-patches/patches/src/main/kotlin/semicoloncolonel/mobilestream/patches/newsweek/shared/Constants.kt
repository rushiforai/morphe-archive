package semicoloncolonel.mobilestream.patches.newsweek.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY = Compatibility(
        name = "Newsweek",
        packageName = "com.newsweek.androidapp",
        description = "The Newsweek news app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF31A1E,
        targets = listOf(
            AppTarget("9.3", versionCode = 1777585202),
        )
    )
}

// The app is built on Pugpig Bolt. Its classes keep their names, so the
// patches match them by class and method name.
internal const val BOLT = "Lcom/kaldorgroup/pugpigbolt/"
