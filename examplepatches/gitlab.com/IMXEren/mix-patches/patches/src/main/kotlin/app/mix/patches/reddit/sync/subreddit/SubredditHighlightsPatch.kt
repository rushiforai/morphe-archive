/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.morphe.patcher.patch.patch

@Suppress("unused")
val subredditHighlightsPatch = patch(
    name = "Show subreddit highlights",
    description = "Pins the subreddit's community highlights atop its hot feed, as on the website.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(subredditPagePatch)

    execute {
        installOkHttpInterceptor("Lapp/mix/extension/syncforreddit/subreddit/HighlightsInterceptor;")
    }
}
