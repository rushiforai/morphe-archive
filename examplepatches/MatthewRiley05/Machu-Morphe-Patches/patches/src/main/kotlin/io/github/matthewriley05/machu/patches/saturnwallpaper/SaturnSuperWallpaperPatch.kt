package io.github.matthewriley05.machu.patches.saturnwallpaper

import app.morphe.patcher.patch.bytecodePatch
import io.github.matthewriley05.machu.patches.saturnwallpaper.Constants.COMPATIBILITY_SATURN_SUPER_WALLPAPER
import io.github.matthewriley05.machu.patches.unitywallpaper.applyUnitySuperWallpaperAospPatches

private const val SATURN_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/saturn/superwallpaper/SaturnSuperWallpaper;"

@Suppress("unused")
val saturnSuperWallpaperPatch = bytecodePatch(
    name = "Saturn Super Wallpaper (AOSP)",
    description = "Makes the official Saturn Super Wallpaper work on non-MIUI Android: " +
        "removes MIUI framework crashes, fixes ambient-mode and weather settings, " +
        "restores the unlock animation, and keeps picker applies stable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SATURN_SUPER_WALLPAPER)

    // Applied with this patch but not listed separately.
    dependsOn(saturnSuperWallpaperResourcePatch)

    // Provides SuperWallpaperAodDelay for the optional screen-off delay patch.
    extendWith("extensions/extension.mpe")

    execute {
        applyUnitySuperWallpaperAospPatches(targetClass = SATURN_SUPER_WALLPAPER)
    }
}
