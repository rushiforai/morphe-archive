/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.shared.firebase.firebaseManifestPatch
import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val analyticsEventFingerprint = Fingerprint(
    returnType = "V",
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/analytics/analytics/MainAnalyticsRepository;" && method.name == "logEvent"
    },
)

@Suppress("unused")
val disableAnalyticsPatch = patch(
    name = "Disable analytics",
    description = "Turns off Firebase Analytics, Crashlytics, Performance and Sessions, and stops events logged through the main analytics repository.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Privacy")
    dependsOn(firebaseManifestPatch())

    execute {
        analyticsEventFingerprint.method.addInstructions(0, "return-void")
    }
}
