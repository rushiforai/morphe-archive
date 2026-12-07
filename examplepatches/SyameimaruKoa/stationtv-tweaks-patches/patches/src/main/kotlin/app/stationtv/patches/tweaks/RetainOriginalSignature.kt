package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.retainOriginalV1Signature
import app.morphe.patcher.patch.retainOriginalV2Signature
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV

val retainOriginalSignaturePatch = patch(
    name = "Retain original signature",
    description = "Keeps the original signature blocks for apps that read their own certificate.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        retainOriginalV1Signature()
        retainOriginalV2Signature()
    }
}
