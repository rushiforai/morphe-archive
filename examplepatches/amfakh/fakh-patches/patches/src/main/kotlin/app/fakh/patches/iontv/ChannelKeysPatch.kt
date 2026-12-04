/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.iontv

import app.fakh.patches.iontv.shared.Constants.COMPATIBILITY_IONTV
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * `MainActivity.dispatchKeyEvent` is the only place the remote is read: D-pad up and down change the channel, and
 * the channel keys only work on the error screen. Swapping the event for the matching D-pad one before anything reads
 * it makes CH+ and CH- change the channel the same way up and down do.
 */
private val dispatchKeyEventFingerprint = Fingerprint(
    definingClass = "Lcom/ion/tv/MainActivity;",
    name = "dispatchKeyEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/KeyEvent;"),
)

@Suppress("unused")
val channelKeysPatch = patch(
    name = "Channel keys",
    description = "Makes the CH+ and CH- keys on the remote change the channel.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_IONTV)
    category("Feature")
    extendWith("extensions/extension.mpe")

    execute {
        dispatchKeyEventFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, Lapp/fakh/extension/iontv/ChannelKeys;->map(Landroid/view/KeyEvent;)Landroid/view/KeyEvent;
                move-result-object p1
            """,
        )
    }
}
