/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.idn

import app.fakh.patches.idn.shared.Constants.COMPATIBILITY_IDN
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val FINGERPRINT_ERROR = "Lmedia/idn/fingerprinting/FingerprintResult\$Error;"

/** FingerprintJSEngine.getFingerprint(Continuation): the only place that builds and asks the FingerprintJS Pro SDK. */
private object GetFingerprintFingerprint : Fingerprint(
    definingClass = "Lmedia/idn/fingerprinting/engines/FingerprintJSEngine;",
    name = "getFingerprint",
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val blockFingerprintingPatch = patch(
    name = "Block device fingerprinting",
    description = "Stops FingerprintJS Pro from collecting and sending a device fingerprint. " +
        "Leave it out if the app keeps asking you to verify.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IDN)
    category("Privacy")

    execute {
        // The suspend function answers with its own error result, so no caller waits: the app then sends no device
        // data and its request header falls back to a random UUID.
        GetFingerprintFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, $FINGERPRINT_ERROR
                const-string v1, "blocked"
                invoke-direct { v0, v1 }, $FINGERPRINT_ERROR-><init>(Ljava/lang/String;)V
                return-object v0
            """,
        )
    }
}
