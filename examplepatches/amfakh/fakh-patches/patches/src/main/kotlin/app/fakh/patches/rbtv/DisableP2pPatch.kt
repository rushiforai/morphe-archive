/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.rbtv

import app.fakh.patches.rbtv.shared.Constants.COMPATIBILITY_RBTV
import app.fakh.patches.fctv.shared.Constants.COMPATIBILITY_FCTV
import app.fakh.patches.rbtv.shared.fixSignatureCheckPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * SwarmCloud's `P2pConfig.isP2pEnabled()` is the one flag the proxies read before they open a tracker connection,
 * and `P2pEngine.validateParams` reads it before wrapping a stream. False is the state the app's own P2P switch
 * (`P2pEngine.disableP2p`) leaves, so the player takes the stream URL as it is. The SDK keeps its class names.
 */
private object IsP2pEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/p2pengine/core/p2p/P2pConfig;",
    name = "isP2pEnabled",
    returnType = "Z",
)

@Suppress("unused")
val disableP2pPatch = patch(
    name = "Disable P2P sharing",
    description = "Stops the app from sharing your connection with other viewers while you watch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RBTV, COMPATIBILITY_FCTV)
    category("Privacy")
    dependsOn(fixSignatureCheckPatch)

    execute {
        // The getter only returns a field, so it has no local register: p0 holds the result.
        IsP2pEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x0
                return p0
            """,
        )
    }
}
