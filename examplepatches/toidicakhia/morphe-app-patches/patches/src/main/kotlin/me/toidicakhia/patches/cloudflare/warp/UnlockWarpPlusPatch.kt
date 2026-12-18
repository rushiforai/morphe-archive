package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

@Suppress("unused")
val unlockWarpPlusPatch = bytecodePatch(
    name = "Spoof WARP+ unlimited UI",
    description = "Shows every account as WARP+ unlimited.",
    default = true
) {
    compatibleWith(WARP_COMPATIBILITY)

    execute {
        // AccountData.b is a final val written only by the constructor, so the
        // account type parameter must be overwritten before the iput-object.
        AccountDataConstructorFingerprint.match().method.addInstructions(
            0,
            "sget-object p2, Lcom/cloudflare/app/data/warpapi/WarpPlusState;->UNLIMITED:Lcom/cloudflare/app/data/warpapi/WarpPlusState;"
        )
    }
}
