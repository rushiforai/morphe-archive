package com.hfbauman.patches.colgate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.hfbauman.patches.colgate.ColgateConstants.COMPATIBILITY_COLGATE_CONNECT

@Suppress("unused")
val disableRetirementPatch = patch(
    name = "Disable app retirement",
    description = "Disables the Dec 12, 2026 decommission kill-switch, local data wiper, and App Retirement nag popup.",
    default = true
) {
    compatibleWith(COMPATIBILITY_COLGATE_CONNECT)

    execute {
        DecommissionDateCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        DecommissionFlagFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        DecommissionDataCleanerFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        RetirementPopupShouldShowFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
