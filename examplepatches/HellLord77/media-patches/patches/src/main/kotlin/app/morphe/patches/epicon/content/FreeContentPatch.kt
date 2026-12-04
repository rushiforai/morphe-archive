package app.morphe.patches.epicon.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly

fun freeContentPatch(
    compatibility: Compatibility,
    getFreePremiumFingerprint: Fingerprint,
    isFreeFingerprint: Fingerprint,
) = patch(
    name = "Free content",
    description = "Marks content as free.",
    default = true,
) {
    compatibleWith(compatibility)

    execute {
        getFreePremiumFingerprint
            .matchSingle()
            .method
            .returnBoxedBooleanEarly(false)

        isFreeFingerprint
            .matchSingle()
            .method
            .returnBoxedBooleanEarly(false)
    }
}
