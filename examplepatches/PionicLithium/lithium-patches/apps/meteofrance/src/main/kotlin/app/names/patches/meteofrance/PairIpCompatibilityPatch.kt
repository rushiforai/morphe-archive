package app.names.patches.meteofrance

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.names.patches.meteofrance.pairip.stripPairipPatch

private val METEO_FRANCE_COMPATIBILITY = Compatibility(
    packageName = "fr.meteo",
    name = "Météo-France",
    targets = listOf(AppTarget(version = "8.8.0")),
)

@Suppress("unused")
val pairIpCompatibilityPatch = patch(
    name = "PairIP Bypass",
    description = "Removes PairIP protection from Météo-France 8.8.0.",
) {
    compatibleWith(METEO_FRANCE_COMPATIBILITY)
    dependsOn(stripPairipPatch)
}
