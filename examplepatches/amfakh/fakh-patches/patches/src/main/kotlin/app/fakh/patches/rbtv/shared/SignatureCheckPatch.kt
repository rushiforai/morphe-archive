/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.rbtv.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.fakh.patches.fctv.shared.Constants.COMPATIBILITY_FCTV
import app.fakh.patches.rbtv.shared.Constants.COMPATIBILITY_RBTV

/**
 * `SplashActivity.onCreate` calls `SignatureUtils.getSignature(Context)`, which compares the SHA-1 of the signing
 * certificate with a hardcoded value and finishes the activity on a mismatch, so a resigned build closes at launch.
 */
private object GetSignatureFingerprint : Fingerprint(
    definingClass = "Lcom/rblive/common/utils/SignatureUtils;",
    name = "getSignature",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val fixSignatureCheckPatch = patch(
    name = "Fix app startup",
    description = "Allows the app to start when it is signed with the Morphe Manager key.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RBTV, COMPATIBILITY_FCTV)
    category("Fix")
    execute {
        GetSignatureFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
