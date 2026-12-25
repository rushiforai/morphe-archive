/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.skyla

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.oneweather.shared.Constants.ONE_WEATHER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly

@Suppress("unused")
val hideSkylaPatch = patch(
    name = "Hide Skyla",
    description = "Hides the Skyla AI assistant, its prompts and the Summarize buttons.",
) {
    compatibleWith(ONE_WEATHER)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        SkylaFeatureEnabledFingerprint.method.returnEarly(false)
    }
}
