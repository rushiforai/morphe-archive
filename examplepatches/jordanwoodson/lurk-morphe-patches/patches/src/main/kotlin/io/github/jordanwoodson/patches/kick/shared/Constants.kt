package io.github.jordanwoodson.patches.kick.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_KICK = Compatibility(
        name = "Kick",
        packageName = "com.kick.mobile",
        // APKMirror ships it as a bundle. Manager only links to APKMirror/Uptodown when this matches.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x53FC18,
        // Original signing cert (apksigner "certificate SHA-256 digest"). bin/apk-add pins it.
        signatures = setOf("b12320227268c9c37e190b493120a7f6ce83c0e9a761f9213df677b58d095b73"),
        targets = listOf(
            // APKMirror's 40.35.9 (versionCode 60007010); waiting on bin/manager-link kick 40.35.9
            // (Morphe's API currently redirects off APKMirror as of 2026-12-10).
            AppTarget(version = "40.35.9"),
        ),
    )

    /** The one Kick version the patches target, for messages. The version is written only in [COMPATIBILITY_KICK]. */
    val KICK_VERSION: String get() = "${COMPATIBILITY_KICK.targets.single().version}"
}
