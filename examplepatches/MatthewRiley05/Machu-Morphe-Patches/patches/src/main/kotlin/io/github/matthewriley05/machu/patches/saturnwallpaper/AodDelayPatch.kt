package io.github.matthewriley05.machu.patches.saturnwallpaper

import app.morphe.patcher.patch.bytecodePatch
import io.github.matthewriley05.machu.patches.saturnwallpaper.Constants.COMPATIBILITY_SATURN_SUPER_WALLPAPER
import io.github.matthewriley05.machu.patches.unitywallpaper.applyUnityAodDelayPatch
import app.morphe.patcher.patch.intSliderOption

private const val SATURN_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/saturn/superwallpaper/SaturnSuperWallpaper;"

/**
 * Delays the AOD zoom-out when the screen turns off. Some devices, including
 * Pixel phones, run a closing animation; without the delay the wallpaper starts
 * its zoom-out while the animation is still playing.
 */
@Suppress("unused")
val saturnSuperWallpaperAodDelayPatch = bytecodePatch(
    name = "Delay screen-off zoom-out (Saturn)",
    description = "Delays the AOD zoom-out on screen-off so the device's closing " +
        "animation can finish first. The delay is configurable (default 500 ms).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SATURN_SUPER_WALLPAPER)

    val delayMs = intSliderOption(
        key = "delay_ms",
        title = "Zoom-out delay (ms)",
        description = "How long to wait before the AOD zoom-out starts when the screen turns off.",
        default = 500,
        min = 100,
        max = 1000,
        step = 50,
    )

    // The SuperWallpaperAodDelay helper is merged by the main patch.
    dependsOn(saturnSuperWallpaperPatch)

    execute {
        applyUnityAodDelayPatch(
            targetClass = SATURN_SUPER_WALLPAPER,
            delayMs = delayMs.value ?: 500,
        )
    }
}
