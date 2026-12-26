package com.caltcoder.snapchat.ui

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapResourcePatch

val amoledThemePatch = snapResourcePatch(
    name = "AMOLED dark theme",
    description = "Makes the dark theme solid pure black (#000000).",
) {
    dependsOn(featureFlagPatch("amoled"))

    execute {
        // Handled via Amoled runtime theme injection
    }
}
