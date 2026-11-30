package dev.filmcraft.patches.neofilm.colorlab

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import dev.filmcraft.patches.neofilm.shared.pairIpCompatibilityPatch
import dev.filmcraft.patches.neofilm.settings.filmcraftSettingsPatch
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigBoolean
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigInt
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigString
import dev.filmcraft.patches.shared.Constants

@Suppress("unused")
val colorLabPatch = patch(
    name = "FilmCraft Color Lab",
    description = "Adds five original film looks to the native Camera and Darkroom selectors: Amber Dusk, Rain Glass, Soft Jade, Dune Print and Silver Salt. Adjust strength, warmth and fade and save up to three recipes in NeoFilm Settings → FilmCraft → Color Lab. Turn Color Lab off or hide its native film cards at any time.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_NEOFILM)
    dependsOn(pairIpCompatibilityPatch, filmcraftSettingsPatch)

    val looks = mapOf(
        "Off" to "OFF",
        "Amber Dusk" to "AMBER_DUSK",
        "Rain Glass" to "RAIN_GLASS",
        "Soft Jade" to "SOFT_JADE",
        "Dune Print" to "DUNE_PRINT",
        "Silver Salt" to "SILVER_SALT",
    )
    val look by stringOption(
        key = "colorLabLook",
        default = "OFF",
        values = looks,
        title = "Initial film look",
        validator = { it in looks.values },
    )
    val strength by intOption(
        key = "colorLabStrength",
        default = 75,
        title = "Initial look strength (%)",
        validator = { it != null && it in 0..100 },
    )

    execute {
        installNativeColorLab()
        setFilmCraftConfigBoolean("isColorLabPatchInstalled", true)
        setFilmCraftConfigString("defaultColorLabLook", look ?: "OFF")
        setFilmCraftConfigInt("defaultColorLabStrength", strength ?: 75)
    }
}
