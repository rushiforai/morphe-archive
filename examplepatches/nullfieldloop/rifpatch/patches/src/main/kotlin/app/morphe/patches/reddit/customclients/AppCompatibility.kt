/*
 * Copyright 2026 nullfieldloop.
 * Derived from wchill/patcheddit (GPLv3 with Section 7 terms; see NOTICE).
 */

package app.morphe.patches.reddit.customclients

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object AppCompatibility {
    internal val RedditIsFunFree =
        Compatibility(
            name = "rif is fun",
            packageName = "com.andrewshu.android.reddit",
            targets = listOf(AppTarget(version = "5.6.22")),
        )

    internal val RedditIsFun = arrayOf(RedditIsFunFree)
}
