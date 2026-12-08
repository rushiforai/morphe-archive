package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/StatInspectorOverlay;"

@Suppress("unused")
val inlineStatInspectorPatch = bytecodePatch(
    name = "Inline stat inspector",
    description = "Adds a searchable window with cat, enemy and stage stats, read from the game files.",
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
