package app.czyeru.patches.battlecats

import app.czyeru.patches.shared.Constants.COMPATIBILITY_BATTLE_CATS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/czyeru/extension/battlecats/DeckToolsOverlay;"

@Suppress("unused")
val deckToolsPatch = bytecodePatch(
    name = "Deck screenshot and presets",
    description = "Adds a screenshot button and named deck notes to the Equip screen. " +
        "Notes are plain text on this phone. They do not read or change your real deck.",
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
