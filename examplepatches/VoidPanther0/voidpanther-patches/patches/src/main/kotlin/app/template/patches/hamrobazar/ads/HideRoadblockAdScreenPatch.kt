package app.template.patches.hamrobazar.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val hideRoadblockAdScreenPatch = patch(
    name = "Hide Hamrobazar roadblock ad screen",
    description = "Skips rendering the roadblock ad screen so ad interstitial UI is not shown.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        RoadblockAdScreenRenderFingerprint.method.returnEarly()
    }
}
