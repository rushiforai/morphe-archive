package com.caltcoder.snapchat.download

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapBytecodePatch

val mediaDownloadPatch = snapBytecodePatch(
    name = "Download media",
    description = "Save snaps, stories, and spotlight videos/images directly to storage without watermarks or notifying the sender.",
) {
    dependsOn(featureFlagPatch("media_download"))

    execute {
        // Feature flag and runtime hooks enabled via MediaDownloader
    }
}
