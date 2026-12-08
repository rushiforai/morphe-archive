/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/compat/AppCompatibilities.kt
 *
 * Central Morphe `Compatibility` metadata so Morphe Manager shows human-readable app names.
 * This repo keeps a music-focused subset; add new music apps here.
 */
package app.morphe.patches.shared.compat

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

@Suppress("MemberVisibilityCanBePrivate")
internal object AppCompatibilities {
    val AMAZON_MUSIC = Compatibility(
        name = "Amazon Music",
        packageName = "com.amazon.mp3",
        appIconColor = 0xFF9900,
    )

    val BANDCAMP = Compatibility(
        name = "Bandcamp",
        packageName = "com.bandcamp.android",
        appIconColor = 0x629AA9,
    )

    val SOUNDCLOUD = Compatibility(
        name = "SoundCloud",
        packageName = "com.soundcloud.android",
        appIconColor = 0x000000,
        targets = listOf(AppTarget("2026.07.23-release")),
    )

    val APPLE_MUSIC = Compatibility(
        name = "Apple Music",
        packageName = "com.apple.android.music",
        appIconColor = 0xFA233B,
    )

    val TIDAL = Compatibility(
        name = "Tidal",
        packageName = "com.aspiro.tidal",
        appIconColor = 0x000000,
        targets = listOf(AppTarget("2.202.0")),
    )
}
