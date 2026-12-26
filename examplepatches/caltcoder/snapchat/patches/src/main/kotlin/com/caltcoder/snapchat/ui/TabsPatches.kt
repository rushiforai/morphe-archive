package com.caltcoder.snapchat.ui

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapBytecodePatch

val removeMapTabPatch = snapBytecodePatch(
    name = "Remove Map tab",
    description = "Removes the Snap Map tab from the bottom navigation bar.",
    default = false,
) {
    dependsOn(featureFlagPatch("map_tab"))
}

val removeStoriesTabPatch = snapBytecodePatch(
    name = "Remove Stories tab",
    description = "Removes the Stories / Discover feed tab from the bottom navigation bar.",
    default = false,
) {
    dependsOn(featureFlagPatch("stories_tab"))
}

val removeSpotlightTabPatch = snapBytecodePatch(
    name = "Remove Spotlight tab",
    description = "Removes the Spotlight tab from the bottom navigation bar.",
    default = false,
) {
    dependsOn(featureFlagPatch("spotlight_tab"))
}

val removeGamesTabPatch = snapBytecodePatch(
    name = "Remove Games tab",
    description = "Removes the Games tab from the navigation bar.",
    default = false,
) {
    dependsOn(featureFlagPatch("games_tab"))
}
