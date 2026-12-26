package app.template.patches.foodmandu.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val disableFirebaseInstanceIdPatch = patch(
    name = "Disable Foodmandu Firebase Analytics instance ID",
    description = "Returns an empty Firebase Analytics instance ID to reduce analytics identifier exposure.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        GetFirebaseInstanceIdFingerprint.method.returnEarly("")
    }
}
