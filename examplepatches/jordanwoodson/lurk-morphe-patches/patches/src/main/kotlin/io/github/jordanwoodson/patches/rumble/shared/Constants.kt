package io.github.jordanwoodson.patches.rumble.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_RUMBLE = Compatibility(
        name = "Rumble",
        packageName = "com.rumble.battles",
        // APKMirror ships it as a bundle. Manager only links to APKMirror/Uptodown when this matches.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x85C742,
        // Original signing cert (apksigner "certificate SHA-256 digest"). bin/apk-add pins it.
        signatures = setOf("eca34178cd915ce443fa1d3900ae6a3b3a3b6532488543d22a39ecb844872b5d"),
        targets = listOf(
            // apks/rumble/3.25.0 (versionCode 936), Google Play arm64-v8a split bundle; waiting on
            // APKMirror release and bin/manager-link rumble 3.25.0 as of 2026-12-10.
            AppTarget(version = "3.25.0"),
        ),
    )
}
