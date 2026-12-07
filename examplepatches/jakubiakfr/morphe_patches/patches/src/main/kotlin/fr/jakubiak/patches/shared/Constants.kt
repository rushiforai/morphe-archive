package fr.jakubiak.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_REMARKABLE = Compatibility(
        name = "reMarkable",
        packageName = "com.remarkable.mobile",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x000000,
        targets = listOf(
            // Native library patches depend on the exact build, so only list tested versions.
            AppTarget(version = "3.29.1", minSdk = 30),
        ),
    )
}
