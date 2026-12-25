package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.bytecodePatch

/**
 * Based on OpenBreezyWeatherPatch.kt from https://github.com/heval99/Heval-Morphe-Patches
 * (GPL-3.0, commit df4d1e3); rewritten for this project on 2026-12-24.
 */
@Suppress("unused")
val openBreezyWeatherPatch = bytecodePatch(
    name = "Open Breezy Weather",
    description = "Long-pressing the hourly weather forecast opens Breezy Weather, if installed, instead of OpenWeather.",
    default = true,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(originalDexCheck)
    extendWith("extensions/niagara/runtime.rve")

    execute { WeatherEdits.preferBreezy { mutableClassDefBy(it) } }
}
