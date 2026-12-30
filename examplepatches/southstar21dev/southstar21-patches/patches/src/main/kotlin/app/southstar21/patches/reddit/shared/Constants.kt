package app.southstar21.patches.reddit.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_REDDIT = Compatibility(
        name = "Reddit",
        packageName = "com.reddit.frontpage",
        // APKMirror only ships Reddit as split bundles.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        signatures = setOf("970b91143813b4c9d5f3634f672c9fcaa5621b4efaaedafd6c235cbbb869736f"),
        targets = listOf(
            // Only this version is offered. Reddit is obfuscated, and the hooks find its bar by shape
            // and by what its classes print. On another build they stop the patch run instead of
            // hooking something that only looks the same, so there's no "any version" target.
            AppTarget(
                version = "2026.40.0",
                minSdk = 32,
            ),
        ),
    )
}
