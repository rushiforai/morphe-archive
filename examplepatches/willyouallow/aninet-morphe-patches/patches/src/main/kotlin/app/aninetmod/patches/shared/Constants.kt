package app.aninetmod.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * AniNet (gagl.aninet.comeback) 0.4.9 / versionCode 591.
     *
     * The app is Flutter based: almost all logic lives in the AOT snapshot
     * (lib/arm64-v8a/libapp.so) and cannot be patched with dex transformations, so the patches
     * below only touch the Android/Dart bridge reachable from Java/Kotlin, plus manifest
     * resources and the native string table.
     *
     * SHA-256 of the official Play signing certificate is declared so Manager refuses APKs
     * repacked with another key.
     */
    val COMPATIBILITY_ANINET = Compatibility(
        name = "AniNet",
        packageName = "gagl.aninet.comeback",
        description = "Anime streaming and manga app.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x111827,
        signatures = setOf(
            "4676a33ff50d70d1b98e3d91a91b7fe34f0ae6309c02d046209b82eea286e204",
        ),
        targets = listOf(
            // Confirmed working target.
            AppTarget(version = "0.4.9", versionCode = 591, minSdk = 24),
            // Same Flutter generation, not verified against a real APK. If a fingerprint
            // does not match the patch fails with PatchException instead of producing a
            // broken build.
            AppTarget(version = "0.4.8", isExperimental = true, minSdk = 24),
            AppTarget(version = "0.4.7", isExperimental = true, minSdk = 24),
        ),
    )
}
