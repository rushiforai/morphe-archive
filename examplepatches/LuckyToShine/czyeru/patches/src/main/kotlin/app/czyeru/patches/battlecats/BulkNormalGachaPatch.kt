package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/NormalGachaController;"

@Suppress("unused")
val bulkNormalGachaPatch = bytecodePatch(
    name = "Bulk Normal Ticket roller",
    description = "Adds a button to the Normal Capsule and storage screens that repeats taps at positions " +
        "you choose. Any touch stops it.",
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
