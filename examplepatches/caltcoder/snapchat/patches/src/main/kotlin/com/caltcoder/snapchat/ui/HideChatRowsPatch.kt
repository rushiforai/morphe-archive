package com.caltcoder.snapchat.ui

import com.caltcoder.snapchat.core.featureFlagPatch
import com.caltcoder.snapchat.snapBytecodePatch

val hideMyAiPatch = snapBytecodePatch(
    name = "Hide My AI",
    description = "Removes the My AI conversation row from the Chat list.",
) {
    dependsOn(featureFlagPatch("my_ai"))
}

val hideTeamSnapchatPatch = snapBytecodePatch(
    name = "Hide Team Snapchat",
    description = "Removes the Team Snapchat conversation row from the Chat list.",
) {
    dependsOn(featureFlagPatch("team_snapchat"))
}
