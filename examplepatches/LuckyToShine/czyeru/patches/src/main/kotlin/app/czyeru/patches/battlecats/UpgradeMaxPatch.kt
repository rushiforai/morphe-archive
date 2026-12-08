package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/UpgradeMacroController;"

@Suppress("unused")
val upgradeMaxPatch = bytecodePatch(
    name = "Upgrade MAX button",
    description = "Adds +10 and MAX buttons to the upgrade screen. They tap the game's own Level Up " +
        "button at a normal speed. Drag a marker onto Level Up once before the first use.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BATTLE_CATS)
    extendWith("extensions/extension.mpe")
    dependsOn(battleCatsBridgePatch)

    execute {
        MyActivityOnCreateFingerprint.method.addInstructions(
            0, "invoke-static { }, $EXTENSION_CLASS->init()V"
        )
    }
}
