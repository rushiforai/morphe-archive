package app.gboard.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val GBOARD = Compatibility(
        name = "Gboard",
        packageName = "com.google.android.inputmethod.latin",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        targets = listOf(
            // Versions the patches were built and checked against.
            AppTarget(
                version = "15.5.8.766552071-release-arm64-v8a"
            ),
            AppTarget(
                version = "15.5.8.766552071-lite_release-arm64-v8a"
            ),
            // Other versions are tried too, and the patches say what is missing when they fail.
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
