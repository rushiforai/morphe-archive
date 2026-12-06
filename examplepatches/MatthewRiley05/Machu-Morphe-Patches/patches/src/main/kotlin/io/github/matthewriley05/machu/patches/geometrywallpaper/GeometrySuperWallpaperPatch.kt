package io.github.matthewriley05.machu.patches.geometrywallpaper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import io.github.matthewriley05.machu.patches.geometrywallpaper.Constants.COMPATIBILITY_GEOMETRY_SUPER_WALLPAPER
import io.github.matthewriley05.machu.patches.unitywallpaper.applyUnitySuperWallpaperAospPatches

private const val GEOMETRY_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/geometry/superwallpaper/GeometrySuperWallpaper;"

private object GeometryDeskPauseDelayFingerprint : Fingerprint(
    definingClass = GEOMETRY_SUPER_WALLPAPER,
    name = "getDeskPauseDelay",
    returnType = "I",
    parameters = emptyList(),
)

private object GeometryWallPaperOffsetDelayFingerprint : Fingerprint(
    definingClass = GEOMETRY_SUPER_WALLPAPER,
    name = "getWallPaperOffsetDelay",
    returnType = "I",
    parameters = emptyList(),
)

@Suppress("unused")
val geometrySuperWallpaperPatch = bytecodePatch(
    name = "Geometry Super Wallpaper (AOSP)",
    description = "Makes the official Geometry Super Wallpaper work on non-MIUI Android: " +
        "removes MIUI framework crashes, fixes ambient-mode and weather settings, " +
        "restores the unlock animation, and keeps picker applies stable.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOMETRY_SUPER_WALLPAPER)

    // Applied with this patch but not listed separately.
    dependsOn(geometrySuperWallpaperResourcePatch)

    // Provides SuperWallpaperAodDelay for the optional screen-off delay patch.
    extendWith("extensions/extension.mpe")

    execute {
        applyUnitySuperWallpaperAospPatches(targetClass = GEOMETRY_SUPER_WALLPAPER)

        // GeometrySuperWallpaper overrides both pause delays from SuperWallpaper; keep them disabled.
        listOf(
            GeometryDeskPauseDelayFingerprint,
            GeometryWallPaperOffsetDelayFingerprint,
        ).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: throw PatchException("Failed to match $fingerprint")

            match.method.returnEarly(Int.MAX_VALUE)
        }
    }
}
