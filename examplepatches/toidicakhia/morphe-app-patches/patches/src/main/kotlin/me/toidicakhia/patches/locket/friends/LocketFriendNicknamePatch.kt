package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketFriendNicknamePatch = locketMarkerPatch(
    name = "Custom friend nicknames",
    description = "Lets you set custom display nicknames for friends in Locket Extra.",
    category = LocketCategories.FRIENDS,
    markMethod = "markFriendNicknamePatchApplied",
    default = false,
    extraDependencies = listOf(locketFriendInfoPatch),
)
