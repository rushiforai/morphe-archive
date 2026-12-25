/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.weather

import app.fakh.patches.weather.shared.Constants.COMPATIBILITY_WEATHER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private val premiumFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Lcom/weather/corgikit/context/AppState;"),
    custom = { method, owner ->
        owner.type == "Lcom/weather/corgikit/context/AppStateExtensionsKt;" && method.name == "premium"
    },
)

@Suppress("unused")
val premiumUnlockPatch = patch(
    name = "Premium unlock",
    description = "Enables Premium features controlled by the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHER)
    category("Premium")

    execute {
        premiumFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
    }
}
