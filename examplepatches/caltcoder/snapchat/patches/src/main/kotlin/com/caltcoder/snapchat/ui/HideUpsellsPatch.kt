package com.caltcoder.snapchat.ui

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapBytecodePatch

val hideUpsellsPatch = snapBytecodePatch(
    name = "Hide Snapchat+ upsells",
    description = "Removes Snapchat+ promo banners, subscription badges, and upgrade prompts from feeds and settings.",
) {
    dependsOn(featureFlagPatch("hide_upsells"))

    execute {
        // Feature flag and runtime hooks enabled via UpsellBlocker
    }
}
