package io.github.matthewriley05.machu.patches.marswallpaper

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intSliderOption
import io.github.matthewriley05.machu.patches.marswallpaper.Constants.COMPATIBILITY_MARS_SUPER_WALLPAPER
import io.github.matthewriley05.machu.patches.unitywallpaper.applyUnityAodDelayPatch

private const val MARS_SUPER_WALLPAPER =
    "Lcom/miui/miwallpaper/mars/superwallpaper/MarsSuperWallpaper;"

/**
 * Delays the AOD zoom-out when the screen turns off. Some devices, including
 * Pixel phones, run a closing animation; without the delay the wallpaper starts
 * its zoom-out while the animation is still playing.
 */
@Suppress("unused")
val marsSuperWallpaperAodDelayPatch = bytecodePatch(
    name = "Delay screen-off zoom-out (Mars)",
    description = "Delays the AOD zoom-out on screen-off so the device's closing " +
        "animation can finish first. The delay is configurable (default 500 ms).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MARS_SUPER_WALLPAPER)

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
    dependsOn(marsSuperWallpaperPatch)

    execute {
        applyUnityAodDelayPatch(
            targetClass = MARS_SUPER_WALLPAPER,
            delayMs = delayMs.value ?: 500,
        )
    }
}
