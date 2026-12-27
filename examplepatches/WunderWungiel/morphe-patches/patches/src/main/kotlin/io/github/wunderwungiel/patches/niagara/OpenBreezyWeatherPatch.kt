package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.patch

/**
 * Based on OpenBreezyWeatherPatch.kt from https://github.com/heval99/Heval-Morphe-Patches
 * (GPL-3.0, commit df4d1e3); rewritten for this project on 2026-12-24.
 */
@Suppress("unused")
val openBreezyWeatherPatch = patch(
    name = "Open Breezy Weather",
    description = "Opens Breezy Weather, if installed, instead of OpenWeather when the hourly weather forecast is long-pressed.",
    default = true,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(analyzedBuildCheck)
    extendWith("extensions/niagara.mpe")

    execute { WeatherEdits.preferBreezy() }
}
