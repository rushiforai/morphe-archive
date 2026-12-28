/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/** Shows the splash ad the server sent (an image or video with a countdown). Returns the report fields, or null. */
private val showSplashAdFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/main/activity/FirstSeemPageActivity;",
    name = "n",
    returnType = "Ljava/util/HashMap;",
    parameters = listOf(),
)

internal val skipSplashAdPatch = bytecodePatch {
    execute {
        // `k()` opens the main screen and finishes the splash, the same exit the activity takes when it has no ad.
        showSplashAdFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual/range { p0 .. p0 }, Lcom/apkpure/aegon/main/activity/FirstSeemPageActivity;->k()V
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
