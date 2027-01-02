package me.toidicakhia.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.ZALO_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.ZALO_COMPATIBILITY

@Suppress("unused")
val zaloDisableForceUpdatePatch = patch(
    name = "Disable force update",
    description = "Prevents the server force_ver check from showing the blocking update dialog " +
        "by making MainTabView.m5(5) return no dialog.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY, ZALO_APKS_COMPATIBILITY)

    execute {
        ZaloForceUpdateDialogFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x5
                if-ne p1, v0, :zalo_force_update_stock
                const/4 v0, 0x0
                return-object v0
                :zalo_force_update_stock
            """.trimIndent(),
        )
    }
}
