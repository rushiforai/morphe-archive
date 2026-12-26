package dev.androidtv.patches.zoom.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    /**
     * Zoom for Home TV 6.7.0.9021 (version code 269), distributed as an `.apks` bundle with
     * `armeabi-v7a` native libraries.
     *
     * Both the DEX and native patches are verified against this exact build. The native patch also
     * pins the SHA-256 of `libzLoader.so` so it refuses other builds.
     */
    val COMPATIBILITY = Compatibility(
        name = "Zoom for Home TV",
        packageName = "us.zoom.tv",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2D8CFF,
        formFactor = FormFactor.TV,
        targets = listOf(
            AppTarget(
                version = "6.7.0.9021",
                versionCode = 269,
                minSdk = 23,
                description = "Android TV build (armeabi-v7a) distributed as an .apks split bundle.",
            )
        )
    )
}
