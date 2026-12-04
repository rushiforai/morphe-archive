package app.czyeru.patches.tiktok.misc.playlists

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.patches.tiktok.privacy.favoritesServicePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val favoritesLibraryPatch = bytecodePatch(
    name = "Scan favorites",
    description = "Adds a button that reads all your favorites and collections, with pauses, and remembers " +
        "them on the phone. Runs only when tapped in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(favoritesServicePatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableFavoritesLibrary()V",
        )
    }
}
