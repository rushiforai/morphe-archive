/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro

import app.fakh.patches.muslimpro.shared.Constants.COMPATIBILITY_MUSLIMPRO
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** The gift icon in the Today header; Compose's trace string names the composable. */
private object ReferralIconFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.bitsmedia.android.today.presentation.ui.preimium.ReferralIcon (ReferralIcon.kt:30)"),
)

/** The invite section of the profile screen. */
private object ProfileReferralFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("com.bitsmedia.android.profile.viewholder.ProfileHeaderReferralSection (ProfileReferralViewHolder.kt:66)"),
)

@Suppress("unused")
val hideGuestPassPatch = patch(
    name = "Hide Guest Pass",
    description = "Removes the gift icon in the header and the invite section and row in the profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MUSLIMPRO)
    category("Feature")

    execute {
        ReferralIconFingerprint.method.addInstructions(0, "return-void")
        ProfileReferralFingerprint.method.addInstructions(0, "return-void")
    }
}
