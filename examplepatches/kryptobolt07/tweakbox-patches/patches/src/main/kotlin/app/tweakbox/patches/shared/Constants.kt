package app.tweakbox.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    /**
     * Reddit (com.reddit.frontpage). Pinned to versions matched against a decompile, and kept
     * in step with Morphe's own Reddit targets so both bundles can be applied in one run.
     */
    val COMPATIBILITY_REDDIT = Compatibility(
        name = "Reddit",
        packageName = "com.reddit.frontpage",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF4500,
        // SHA-256 of Reddit's signing certificate: refuses repackaged or modified originals.
        signatures = setOf(
            "970b91143813b4c9d5f3634f672c9fcaa5621b4efaaedafd6c235cbbb869736f"
        ),
        targets = listOf(
            // APKMirror universal, Android 12L+ (2650001).
            AppTarget(
                version = "2026.50.0",
                minSdk = 32
            ),
            // APKMirror's universal and arm64 bundles share identical dex (checked 2026-12-09).
            AppTarget(
                version = "2026.49.0",
                minSdk = 32
            )
        )
    )
}
