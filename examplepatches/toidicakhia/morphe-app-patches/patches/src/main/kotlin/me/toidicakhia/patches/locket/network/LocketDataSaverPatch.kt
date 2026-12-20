package me.toidicakhia.patches.locket.network

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

@Suppress("unused")
val locketDataSaverPatch = locketConfigTogglePatch(
    name = "Data saver",
    description = "Lowers outgoing upload thumbnail size and quality to save mobile data (overrides HQ Thumbnails while on). Applies after restart. Toggleable in Locket Extra.",
    category = LocketCategories.NETWORK,
    markMethod = "markDataSaverPatchApplied",
    default = false,
)
