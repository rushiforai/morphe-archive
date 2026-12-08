package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/BattleHudOverlay;"

@Suppress("unused")
val battleHudPatch = bytecodePatch(
    name = "Battle pillarbox HUD",
    description = "Adds a time and frame counter, a cannon timer you start yourself, and repeated deploy " +
        "taps at positions you choose. Any touch stops the taps.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTLE_CATS)

    dependsOn(battleCatsBridgePatch)

    execute {
        MyActivityOnCreateFingerprint.method.addInstructions(
            0, "invoke-static { }, $EXTENSION_CLASS->init()V"
        )
    }
}
