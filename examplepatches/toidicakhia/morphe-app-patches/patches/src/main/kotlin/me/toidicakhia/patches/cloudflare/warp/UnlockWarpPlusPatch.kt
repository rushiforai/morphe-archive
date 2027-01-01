package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY

@Suppress("unused")
val unlockWarpPlusPatch = patch(name = "Spoof WARP+ unlimited UI",
    description = "Shows every account as WARP+ unlimited.", default = true) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpAboutPatch)
    dependsOn(warpExtraPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // AccountData.b is a final val written only by the constructor, so the
        // account type parameter must be overwritten before the iput-object.
        AccountDataConstructorFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {p2}, $WARP_EXTRA_RUNTIME->warpPlusState(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, Lcom/cloudflare/app/data/warpapi/WarpPlusState;
            """.trimIndent(),
        )
    }
}
