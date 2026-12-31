package io.github.prolauncher.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PRO_LAUNCHER = Compatibility(
        name = "Pro Launcher",
        packageName = "app.prolauncher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x111111,
        targets = listOf(
            AppTarget(
                // Deliberately not pinned: this is an internal test patch that
                // should be offered for new Pro Launcher builds.
                version = null,
            ),
        ),
    )
}
