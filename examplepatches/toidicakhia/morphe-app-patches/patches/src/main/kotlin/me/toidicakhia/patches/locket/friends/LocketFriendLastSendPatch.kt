package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.chat.locketChatPreviewPatch
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketFriendLastSendPatch = locketMarkerPatch(
    name = "Friend last locket timestamp",
    description = "Tracks and displays the date and relative time ago of your friends' latest Lockets.",
    category = LocketCategories.FRIENDS,
    markMethod = "markFriendLastSendPatchApplied",
    default = false,
    extraDependencies = listOf(locketChatPreviewPatch),
)
