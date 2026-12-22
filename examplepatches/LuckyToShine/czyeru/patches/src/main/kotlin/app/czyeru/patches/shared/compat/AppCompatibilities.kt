/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/compat/AppCompatibilities.kt
 *
 * Central Morphe `Compatibility` metadata so Morphe Manager shows human-readable app names.
 */
package app.czyeru.patches.shared.compat

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object AppCompatibilities {
    private const val TIKTOK_COLOR = 0xFE2C55

    /**
     * Target: TikTok global package, 48.1.3, 48.0.2, 47.6.3, 47.4.3 and 47.2.41. Every TikTok
     * fingerprint is kept resolving on all five builds, so none is dropped when a newer one is added; where
     * 48.1.3 renamed an obfuscated member, the patch picks the name of the build it runs on.
     */
    fun tiktok(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = "TikTok",
            packageName = "com.zhiliaoapp.musically",
            appIconColor = TIKTOK_COLOR,
            targets = listOf(
                AppTarget("48.3.2"),
                AppTarget("48.1.3"),
                AppTarget("48.0.2"),
                AppTarget("47.6.3"),
                AppTarget("47.4.3"),
                AppTarget("47.2.41"),
            ),
        ),
    )

    /**
     * TikTok 48.1.3 and 48.0.2 only: patches ported from Hushfeed's 48.0.2 build, whose fingerprints
     * and reviewed file hashes have not been checked against the 47.x builds.
     */
    fun tiktok48(): Array<Compatibility> = arrayOf(
        Compatibility(
            name = "TikTok",
            packageName = "com.zhiliaoapp.musically",
            appIconColor = TIKTOK_COLOR,
            targets = listOf(AppTarget("48.3.2"), AppTarget("48.1.3"), AppTarget("48.0.2")),
        ),
    )
}
