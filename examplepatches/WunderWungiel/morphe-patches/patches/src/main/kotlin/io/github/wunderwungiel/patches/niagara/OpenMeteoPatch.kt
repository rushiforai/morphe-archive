package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.bytecodePatch

/**
 * Based on CustomWeatherProviderPatch.kt from https://github.com/heval99/Heval-Morphe-Patches
 * (GPL-3.0, commit df4d1e3); rewritten for this project on 2026-12-24.
 */
@Suppress("unused")
val openMeteoPatch = bytecodePatch(
    name = "Open-Meteo weather",
    description = "Gets the weather tile's forecast from Open-Meteo.com, so it works without a Niagara account. Sends the forecast location to Open-Meteo.",
    default = true,
) {
    compatibleWith(NiagaraBuild.compatibility)
    dependsOn(originalDexCheck)
    extendWith("extensions/niagara/runtime.rve")

    execute { WeatherEdits.useOpenMeteo { mutableClassDefBy(it) } }
}
