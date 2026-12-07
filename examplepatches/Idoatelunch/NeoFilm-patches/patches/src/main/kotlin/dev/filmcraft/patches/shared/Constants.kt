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
    const val NEOFILM_CANDIDATE_VERSION = "1.6.6"
    const val NEOFILM_CANDIDATE_VERSION_CODE = 53
    const val NEOFILM_CANDIDATE_171_VERSION = "1.7.1"
    const val NEOFILM_CANDIDATE_171_VERSION_CODE = 55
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
            ),
            AppTarget(
                version = NEOFILM_CANDIDATE_VERSION,
                versionCode = NEOFILM_CANDIDATE_VERSION_CODE,
                minSdk = 26,
                description = "Verified against official Play-signed NeoFilm 1.6.6 (versionCode 53)."
            ),
            AppTarget(
                version = NEOFILM_CANDIDATE_171_VERSION,
                versionCode = NEOFILM_CANDIDATE_171_VERSION_CODE,
                minSdk = 26,
                description = "Verified against official Play-signed NeoFilm 1.7.1 (versionCode 55)."
            )
        )
    )

    val COMPATIBILITY_NEOFILM_ORDINARY = Compatibility(
        name = "NeoFilm (testing candidate)",
        packageName = NEOFILM_PACKAGE_NAME,
        description = "FilmCraft features and internal startup compatibility targeting NeoFilm 1.6.5, 1.6.6, and 1.7.1.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1A1A1A,
        signatures = setOf(NEOFILM_PLAY_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(
                version = NEOFILM_VERSION,
                versionCode = NEOFILM_VERSION_CODE,
                minSdk = 26,
                description = "Verified against official Play-signed NeoFilm 1.6.5 (versionCode 52)."
            ),
            AppTarget(
                version = NEOFILM_CANDIDATE_VERSION,
                versionCode = NEOFILM_CANDIDATE_VERSION_CODE,
                minSdk = 26,
                description = "Verified against official Play-signed NeoFilm 1.6.6 (versionCode 53)."
            ),
            AppTarget(
                version = NEOFILM_CANDIDATE_171_VERSION,
                versionCode = NEOFILM_CANDIDATE_171_VERSION_CODE,
                minSdk = 26,
                description = "Verified against official Play-signed NeoFilm 1.7.1 (versionCode 55)."
            )
        )
    )
}
