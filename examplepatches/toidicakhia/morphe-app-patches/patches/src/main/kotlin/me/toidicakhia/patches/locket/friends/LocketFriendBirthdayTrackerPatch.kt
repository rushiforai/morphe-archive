package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketFriendBirthdayTrackerPatch = locketMarkerPatch(
    name = "Local friend birthday tracker",
    description = "Save friends' birthdays in Locket Extra → Friends & Network. Stores the month and day " +
        "on this device and shows a cake badge on their friend rows on their birthday.",
    category = LocketCategories.FRIENDS,
    markMethod = "markFriendBirthdayTrackerPatchApplied",
    default = false,
    extraDependencies = listOf(locketFriendRowPatch),
)
