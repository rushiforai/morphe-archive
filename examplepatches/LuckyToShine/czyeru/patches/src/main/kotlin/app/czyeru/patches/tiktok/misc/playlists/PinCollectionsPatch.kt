package app.czyeru.patches.tiktok.misc.playlists

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.interaction.favorites.quickSaveListHookPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val pinCollectionsPatch = bytecodePatch(
    name = "Pin collections",
    description = "Hold a collection's card on the Collections page to pin or unpin it. Pinned collections " +
        "come first on that page, the save sheet and the quick-save popup. On by default. Turn it off in " +
        "Erudite settings > Collections.",
    default = true,
) {
    dependsOn(collectionListHookPatch, collectionCardLabelPatch, quickSaveListHookPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enablePinCollections()V",
        )
    }
}
