/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/** The experiment lookup that every app detail page asks (`ExpManager`), taking the experiment's name and the key to read from it. */
private val experimentFingerprint = Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(string("groupKey"), string("key")),
)

internal val disableShareIconAnimationPatch = bytecodePatch {
    execute {
        // Both app detail screens start the icon cycling only when this experiment answers "show".
        experimentFingerprint.method.addInstructionsWithLabels(
            0,
            """
                const-string v0, "exp_detail_page_share_animation"
                invoke-virtual { p0, v0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :other
                const/4 v0, 0x0
                return v0
                :other
                nop
            """,
        )
    }
}
