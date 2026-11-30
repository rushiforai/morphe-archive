package dev.filmcraft.patches.neofilm.analog

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import dev.filmcraft.patches.neofilm.shared.renderEffectsPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.pairIpCompatibilityPatch
import dev.filmcraft.patches.shared.Constants

@Suppress("unused")
val analogImperfectionsPatch = patch(
    name = "Analog imperfections",
    description = "Adds authentic-looking 35mm aging to photos: Subtle, Authentic and Expired film profiles, emulsion color drift, dust and fibers, edge patina and optical vignette. Each effect has its own strength and toggle; master intensity defaults to 50%. Turn the entire effect off, adjust levels or randomize renders in NeoFilm Settings → FilmCraft → Analog imperfections.",
    default = true
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(pairIpCompatibilityPatch, renderEffectsPatch)

    val intensity by intOption(
        key = "intensity",
        default = 50,
        values = mapOf(
            "Subtle (20%)" to 20,
            "Classic 35mm (35%)" to 35,
            "Recommended (50%)" to 50,
            "Vintage Roll (55%)" to 55,
            "Heavily Aged (80%)" to 80
        ),
        title = "Aging intensity",
        description = "Initial default master strength of organic analog imperfections (0 to 100).",
        validator = { it != null && it in 0..100 }
    )

    val enableColorDrift by booleanOption(
        key = "enableColorDrift",
        default = true,
        title = "Emulsion color drift",
        description = "Initial default for subtle per-shot warm, cool, or archival color-cast variation."
    )

    val enableOrganicDust by booleanOption(
        key = "enableOrganicDust",
        default = true,
        title = "Organic micro-dust & fibers",
        description = "Initial default for unique, resolution-scaled micro-dust specks and delicate cellulose fibers."
    )

    val enableEdgePatina by booleanOption(
        key = "enableEdgePatina",
        default = true,
        title = "Aged edge patina",
        description = "Initial default for subtle asymmetric warm edge discoloration mimicking vintage camera light seals."
    )

    val enableOpticalVignette by booleanOption(
        key = "enableOpticalVignette",
        default = true,
        title = "Vintage optical vignette",
        description = "Initial default for subtle off-center lens corner falloff characteristic of classic rangefinders."
    )

    val randomizeEveryRender by booleanOption(
        key = "randomizeEveryRender",
        default = false,
        title = "Randomize on every render",
        description = "Initial default for regenerating fresh random aging on every Darkroom preview or export."
    )

    execute {
        setFilmCraftConfigBoolean("isAnalogPatchInstalled", true)
        setFilmCraftConfigBoolean("defaultAnalogEnabled", true)
        setFilmCraftConfigInt("defaultAnalogIntensity", (intensity ?: 50).coerceIn(0, 100))
        setFilmCraftConfigBoolean("defaultAnalogColorDrift", enableColorDrift != false)
        setFilmCraftConfigBoolean("defaultAnalogOrganicDust", enableOrganicDust != false)
        setFilmCraftConfigBoolean("defaultAnalogEdgePatina", enableEdgePatina != false)
        setFilmCraftConfigBoolean("defaultAnalogOpticalVignette", enableOpticalVignette != false)
        setFilmCraftConfigBoolean("defaultAnalogRandomize", randomizeEveryRender == true)
    }
}
