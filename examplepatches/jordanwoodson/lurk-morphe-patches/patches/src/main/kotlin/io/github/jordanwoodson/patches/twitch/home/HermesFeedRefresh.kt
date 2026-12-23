package io.github.jordanwoodson.patches.twitch.home

import io.github.jordanwoodson.patches.twitch.shared.HermesBundle

internal const val NO_FEED_REFRESH = "no_feed_refresh"

/**
 * React Native Home's Live page mounts useFeedStaleRefresh, whose effect does what a pull down does when the app comes
 * back and the feed is older than 15 minutes. It is a hook of its own and returns nothing, so without its body the
 * feed is only loaded on the first visit and by the viewer.
 */
internal fun HermesBundle.keepFeedOnReturn() = returnAtEntry("useFeedStaleRefresh", NO_FEED_REFRESH, defaultEnabled = false)
