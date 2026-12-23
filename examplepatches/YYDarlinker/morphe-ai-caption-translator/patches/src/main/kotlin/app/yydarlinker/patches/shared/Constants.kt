package app.yydarlinker.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val YOUTUBE = Compatibility(
        name = "YouTube",
        packageName = "com.google.android.youtube",
        apkFileType = ApkFileType.APK_REQUIRED,
        appIconColor = 0xFF0033,
        signatures = setOf(
            "5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6",
            "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a"
        ),
        // Explicit YouTube targets verified with the corresponding official patch bundle.
        // This is a finite list; new versions still require structural/composition verification.
        targets = listOf(
            AppTarget(version = "21.50.524", minSdk = 29, isExperimental = true),
            AppTarget(version = "21.49.128", minSdk = 29, isExperimental = true),
            AppTarget(version = "21.47.485", minSdk = 29, isExperimental = true),
            AppTarget(version = "21.35.448", minSdk = 29)
        )
    )
}
