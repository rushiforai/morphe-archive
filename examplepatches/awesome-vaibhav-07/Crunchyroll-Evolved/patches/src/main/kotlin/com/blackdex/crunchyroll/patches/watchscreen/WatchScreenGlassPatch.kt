package com.blackdex.crunchyroll.patches.watchscreen

import com.blackdex.crunchyroll.patches.player.playerControlsHooksPatch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch

@Suppress("unused")
val watchEpisodeCardPatch = featurePatch(
    name = "Watch Screen Episode Header Card",
    description = "Applies Liquid Glass glowing card styling to the episode title, rating, like/dislike, and download actions section on portrait WatchScreenActivity.",
    category = Constants.CATEGORY_WATCH,
    flagMethod = "isWatchEpisodeCard",
    playerControlsHooksPatch,
)

@Suppress("unused")
val watchContentAdvisoryCardPatch = featurePatch(
    name = "Watch Screen Content Advisory Card",
    description = "Styles the Content Advisory section on portrait WatchScreenActivity with a warm-orange rim glow Liquid Glass card.",
    category = Constants.CATEGORY_WATCH,
    flagMethod = "isWatchContentAdvisoryCard",
    playerControlsHooksPatch,
)

@Suppress("unused")
val watchNextEpisodeDubSubPatch = featurePatch(
    name = "Next Episode Card Dub/Sub Label",
    description = "Displays dynamic upcoming episode availability (◆ Dub | Sub, ◆ Dub, ◆ Sub, or hidden) directly beneath the episode title on the Next Episode card via ViewOverlay.",
    category = Constants.CATEGORY_WATCH,
    flagMethod = "isWatchNextEpisodeDubSub",
    playerControlsHooksPatch,
)

@Suppress("unused")
val watchAllEpisodesPillPatch = featurePatch(
    name = "Watch Screen All Episodes Pill & Next Card",
    description = "Styles the Next Episode card, clean section header, rounded thumbnail/progress tint, and centered orange-rimmed All Episodes pill button.",
    category = Constants.CATEGORY_WATCH,
    flagMethod = "isWatchAllEpisodesPill",
    playerControlsHooksPatch,
)
