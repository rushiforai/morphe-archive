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

private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/api/InfoEndpointInterceptor;"

@Suppress("unused")
val fixInfoEndpointPatch = patch(
    name = "Fix /api/info endpoint",
    description = "Emulates /api/info.json post lookups via /comments/<id>.json, " +
            "indirectly fixing Reddit gallery loading.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch)

    execute {
        installOkHttpInterceptor(INTERCEPTOR)
    }
}
