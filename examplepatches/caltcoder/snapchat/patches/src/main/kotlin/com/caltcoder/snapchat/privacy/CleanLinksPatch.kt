package com.caltcoder.snapchat.privacy

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapBytecodePatch

val cleanLinksPatch = snapBytecodePatch(
    name = "Clean tracking links",
    description = "Strips tracking and analytics parameters (share_id, locale, sid, etc.) from shared Snapchat URLs.",
) {
    dependsOn(featureFlagPatch("clean_links"))

    execute {
        // Feature flag and runtime hooks enabled via CleanLinks
    }
}
