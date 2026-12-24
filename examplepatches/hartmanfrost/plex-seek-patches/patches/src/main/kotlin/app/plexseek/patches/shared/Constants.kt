package app.plexseek.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PLEX = Compatibility(
        name = "Plex",
        packageName = "com.plexapp.android",
        // Google Play ships Plex as a split APK set (base + ABI + density), APKMirror as APKM.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE5A00D,
        targets = listOf(
            // Fingerprints only use log strings and method shapes, so newer builds are likely to work.
            AppTarget(
                version = null,
                isExperimental = true
            ),
            // The builds these patches were verified against (versionCodes 971050679, 971050610).
            AppTarget(
                version = "2026.24.1"
            ),
            AppTarget(
                version = "2026.23.1"
            )
        )
    )
}
