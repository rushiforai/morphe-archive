/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.mix.patches.reddit.sync.web.webSessionFallbackPatch
import app.morphe.patcher.patch.patch

/**
 * The subreddit's website page, loaded through the web session and shared by the features reading
 * it, so selecting several of them loads each page once.
 */
internal val subredditPagePatch = patch {
    dependsOn(sharedExtensionPatch, webSessionFallbackPatch)

    execute {
        installOkHttpInterceptor("Lapp/mix/extension/syncforreddit/subreddit/SubredditPageInterceptor;")
    }
}
