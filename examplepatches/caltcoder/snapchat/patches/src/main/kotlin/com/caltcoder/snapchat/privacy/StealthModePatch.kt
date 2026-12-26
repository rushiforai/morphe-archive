package com.caltcoder.snapchat.privacy

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapBytecodePatch

val stealthModePatch = snapBytecodePatch(
    name = "Stealth mode",
    description = "Suppresses screenshot and screen recording detection alerts when viewing snaps or chats.",
) {
    dependsOn(featureFlagPatch("stealth_mode"))

    execute {
        // Feature flag and runtime hooks enabled via StealthMode
    }
}
