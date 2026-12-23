/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.fakh.patches.shared.offOnMount
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

/** The application's attachBaseContext, which runs before anything reads the app's signature. */
private object AttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/application/MyApplication;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val fixSignInPatch = patch(
    name = "Fix sign-in",
    description = "Makes signing in work in the patched app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Fix")
    availability(offOnMount)
    extendWith("extensions/extension.mpe")

    execute {
        AttachBaseContextFingerprint.method.addInstruction(
            0,
            "invoke-static { }, Lapp/fakh/extension/goodreads/SignatureSpoof;->install()V",
        )
    }
}
