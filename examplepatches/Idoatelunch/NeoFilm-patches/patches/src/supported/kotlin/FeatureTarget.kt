package dev.filmcraft.patches.neofilm.shared

import app.morphe.patcher.patch.Patch
import dev.filmcraft.patches.shared.Constants

internal val featureCompatibility get() = Constants.COMPATIBILITY_NEOFILM
internal fun featureDependencies(required: Patch) = arrayOf(pairIpCompatibilityPatch, required)
