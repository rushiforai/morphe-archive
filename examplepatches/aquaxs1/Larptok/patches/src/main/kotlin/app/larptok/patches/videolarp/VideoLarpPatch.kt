package app.larptok.patches.videolarp

import app.larptok.patches.hub.larptokHubPatch
import app.larptok.patches.shared.Constants.COMPATIBILITY_TIKTOK
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val videoLarpPatch = bytecodePatch(
    name = "Video Larp",
    description = "Adds a Larp button to the share sheet to change a video's likes, comments, saves, " +
        "shares and caption. Only shown on this device. Turn it off in the Larptok Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    dependsOn(larptokHubPatch)
    extendWith("extensions/extension.mpe")

    execute {
        hookCounts()
        hookStatisticsLink()
        hookDescLink()
        hookCaptionView()
        hookCaptionBind()
        hookShareAction()
    }
}
