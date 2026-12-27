package io.github.slyakotdev.patches.childgrowthtracker.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CHILD_GROWTH_TRACKER = Compatibility(
        name = "Child Growth Tracker",
        packageName = "com.abqappsource.childgrowthtracker",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xC7D4ED,
        targets = listOf(
            AppTarget(
                version = "A.2026.12.15",
            ),
            AppTarget(
                version = "A.2026.11.12",
            ),
            // Older XAPK split with the armeabi-v7a native library. Same patchable code paths.
            AppTarget(
                version = "A.2026.11.07",
            ),
        ),
    )
}
