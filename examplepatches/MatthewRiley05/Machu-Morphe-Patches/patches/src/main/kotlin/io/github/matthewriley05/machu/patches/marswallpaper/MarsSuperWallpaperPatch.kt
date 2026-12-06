package io.github.matthewriley05.machu.patches.marswallpaper

import app.morphe.patcher.patch.bytecodePatch
import io.github.matthewriley05.machu.patches.marswallpaper.Constants.COMPATIBILITY_MARS_SUPER_WALLPAPER
import io.github.matthewriley05.machu.patches.unitywallpaper.applyUnitySuperWallpaperAospPatches

private const val MARS_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/mars/superwallpaper/MarsSuperWallpaper;"
private const val MARS_POSITION_CLASS =
    "Lio/github/matthewriley05/machu/extension/mars/MarsPosition;"

@Suppress("unused")
val marsSuperWallpaperPatch = bytecodePatch(
    name = "Mars Super Wallpaper (AOSP)",
    description = "Makes the official Mars Super Wallpaper work on non-MIUI Android: " +
        "removes MIUI framework crashes, fixes ambient-mode and weather settings, adds the " +
        "five desk positions, restores the unlock animation, and keeps picker applies stable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MARS_SUPER_WALLPAPER)

    // Applied with this patch but not listed separately.
    dependsOn(marsSuperWallpaperResourcePatch)

    // Adds MarsSuperWallpaper1..4 and the position helper.
    extendWith("extensions/extension.mpe")

    execute {
        applyUnitySuperWallpaperAospPatches(
            targetClass = MARS_SUPER_WALLPAPER,
            positionClass = MARS_POSITION_CLASS,
        )
    }
}
