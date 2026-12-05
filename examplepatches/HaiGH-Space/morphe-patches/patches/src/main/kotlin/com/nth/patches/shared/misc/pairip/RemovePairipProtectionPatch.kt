package com.nth.patches.shared.misc.pairip

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.snaptranslate.shared.SnapTranslateConstants.COMPATIBILITY_SNAP_TRANSLATE

@Suppress("unused")
val removePairipProtectionPatch: Patch = patch(
    name = "Remove PairIP Protection",
    description = "Removes Google PairIP license verification checks and prevents startup paywall/error triggers.",
    default = true
) {
    compatibleWith(
        COMPATIBILITY_SNAP_TRANSLATE
    )

    execute {
        if (classDefByOrNull(LICENSE_CLIENT_CLASS) == null) return@execute
        InitializeLicenseCheckFingerprint.method.returnEarly()
    }
}
