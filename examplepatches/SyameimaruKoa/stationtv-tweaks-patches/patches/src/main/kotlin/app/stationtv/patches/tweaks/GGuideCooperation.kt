package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.GetEnableGGuideCooperationFingerprint

val gGuideCooperationPatch = patch(
    name = "Allow dGuide cooperation",
    description = "Controls dGuide intent cooperation independently of PIXELA transmissions.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    val allowCooperation by booleanOption(
        key = "Allow dGuide cooperation",
        default = true,
        description = "Allow dGuide to open programs and reservations in StationTV."
    )

    execute {
        GetEnableGGuideCooperationFingerprint.method.returnEarly(allowCooperation ?: true)
    }
}
