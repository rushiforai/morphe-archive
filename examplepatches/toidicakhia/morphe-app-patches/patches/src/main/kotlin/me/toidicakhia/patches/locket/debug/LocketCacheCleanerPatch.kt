package me.toidicakhia.patches.locket.debug

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketCacheCleanerPatch = locketMarkerPatch(
    name = "Thumbnail and cache cleaner",
    description = "Adds a one-tap thumbnail and media cache cleaner with live size reporting to Locket Extra.",
    category = LocketCategories.DEBUG,
    markMethod = "markCacheCleanerPatchApplied",
    default = false,
)
