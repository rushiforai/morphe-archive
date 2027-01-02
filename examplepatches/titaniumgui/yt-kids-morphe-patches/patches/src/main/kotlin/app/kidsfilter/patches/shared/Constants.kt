package app.kidsfilter.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** Package name of the official YouTube Kids app. */
    const val YOUTUBE_KIDS_PACKAGE_NAME = "com.google.android.apps.youtube.kids"

    val COMPATIBILITY_YOUTUBE_KIDS = Compatibility(
        name = "YT Kids", // App name as it appears in the Android launcher.
        packageName = YOUTUBE_KIDS_PACKAGE_NAME,
        // APKMirror ships this version as a single universal APK.
        apkFileType = ApkFileType.APK,
        appIconColor = 0xFF0000,
        targets = listOf(
            AppTarget(version = "11.50.541", isExperimental = true),
            AppTarget(version = "11.46.543"),
        ),
    )

    /** Extension package (Java). */
    const val EXTENSION_PACKAGE = "Lapp/kidsfilter/extension"
}
