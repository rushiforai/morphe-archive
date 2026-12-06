/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.api

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.morphe.patcher.patch.patch

private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/api/ThreadPathInterceptor;"

@Suppress("unused")
val fixThreadPathPatch = patch(
    name = "Fix redirected threads",
    description = "Opens threads in subreddits whose thread links the API redirects to a subreddit search.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        installOkHttpInterceptor(INTERCEPTOR)
    }
}
