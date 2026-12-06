/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.customfeeds.hackernews

import app.mix.patches.reddit.sync.upstream.humzakh.customfeeds.FeedSort
import app.mix.patches.reddit.sync.upstream.humzakh.customfeeds.customFeedPatch

private val HACKER_NEWS_SORTS = listOf(
    FeedSort("Best", "ic_star_outline_white_24dp"),
    FeedSort("Hot", "outline_whatshot_24"),
    FeedSort("New", "outline_new_24"),
    FeedSort("Ask", "outline_help_outline_24"),
    FeedSort("Show", "ic_trending_up_white_24dp"),
    FeedSort("Jobs", "outline_bar_chart_24")
)

@Suppress("unused")
val hackerNewsPatch = customFeedPatch(
    name = "Hacker News Feed",
    description = "Integrates Hacker News (news.ycombinator.com) into Reddit Sync as a custom feed.",
    feedName = "Hacker News",
    extensionClass = "Lapp/mix/extension/syncforreddit/feeds/HackerNewsExtension;",
    hosts = listOf("news.ycombinator.com"),
    sorts = HACKER_NEWS_SORTS,
)
