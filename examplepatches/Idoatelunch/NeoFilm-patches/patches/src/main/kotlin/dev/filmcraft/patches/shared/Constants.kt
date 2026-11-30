package dev.filmcraft.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Shared target compatibility and extension metadata for NeoFilm — Vintage Film Camera.
 */
object Constants {
    const val NEOFILM_PACKAGE_NAME = "com.zerodev.neofilm"
    const val NEOFILM_VERSION = "1.6.5"
    const val NEOFILM_VERSION_CODE = 52
    const val NEOFILM_EXTENSION_PATH = "extensions/neofilm.mpe"
    const val NEOFILM_PLAY_SIGNATURE_SHA256 =
        "e7d22f43386f60054eb26320bd1a579a5a27c4403badca2c9e9f5b096490127f"

    val COMPATIBILITY_NEOFILM = Compatibility(
        name = "NeoFilm",
        packageName = NEOFILM_PACKAGE_NAME,
        description = "Vintage Film Camera",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1A1A1A,
        signatures = setOf(NEOFILM_PLAY_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = NEOFILM_VERSION,
                versionCode = NEOFILM_VERSION_CODE,
                minSdk = 26,
                description = "Verified against official Play-signed NeoFilm 1.6.5 (versionCode 52)."
            )
        )
    )
}
