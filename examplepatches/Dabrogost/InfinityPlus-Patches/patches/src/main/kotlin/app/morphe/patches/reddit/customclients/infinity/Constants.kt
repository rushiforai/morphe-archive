/*
 * Copyright 2026 wchill.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.patches.reddit.customclients.infinity

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val InfinityCompatible = arrayOf(
    Compatibility(
        name = "Infinity for Reddit+",
        packageName = "ml.docilealligator.infinityforreddit.plus",
        targets = listOf(
            AppTarget(
                version = "8.4.1",
                description = "Recommended version."
            ),
            AppTarget(
                version = "8.4.0",
                description = "Previously supported version."
            ),
            AppTarget(
                version = "8.3.5",
                description = "Previously supported version."
            ),
            AppTarget(
                version = "8.3.4",
                description = "Previously supported version."
            ),
            AppTarget(
                version = null,
                isExperimental = true,
                description = "Other versions may work but have not been verified."
            )
        )
    )
)
