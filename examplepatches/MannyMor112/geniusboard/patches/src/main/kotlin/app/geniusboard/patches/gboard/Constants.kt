package app.geniusboard.patches.gboard

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
    const val DEFAULT_CLONED_PACKAGE = "com.google.android.inputmethod.latin.genius"
    const val DEFAULT_CLONED_LABEL = "GeniusBoard"

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = GBOARD_PACKAGE,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            ),
            AppTarget(
                version = "18.5.4.993608717-release-arm64-v8a",
                minSdk = 32
            )
        )
    )
}
