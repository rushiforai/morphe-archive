package app.southstar21.patches.x.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_X = Compatibility(
        name = "X",
        packageName = "com.twitter.android",
        // APKMirror only ships X as split bundles.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            // Only this version is offered. X is obfuscated all through, and the hooks find its bar by
            // shape and by what its classes print. On another build they stop the patch run instead
            // of hooking something that only looks the same, so there's no "any version" target.
            AppTarget(
                version = "12.53.0-prod.01",
                // Android 9. APKMirror has this version in two bundles with the same code: one runs from
                // Android 9, the other one from Android 12L.
                minSdk = 28,
            ),
        ),
    )
}
