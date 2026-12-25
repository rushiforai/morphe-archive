/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val adFreeFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Lcom/weather/corgikit/context/AppState;"),
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/context/AppStateExtensionsKt;" && method.name == "adFree"
    },
)

@Suppress("unused")
val hideAdsPatch = patch(
    name = "Hide ads",
    description = "Removes ads controlled by the app's Helios ad-free check.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Ads")

    execute {
        adFreeFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
