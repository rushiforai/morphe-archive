package app.czyeru.patches.tiktok.misc.playlists

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch

private fun BytecodePatchContext.enable(name: String) = SettingsStatusLoadFingerprint.method.addInstruction(
    0,
    "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->$name()V",
)

@Suppress("unused")
val collectionTotalsPatch = bytecodePatch(
    name = "Total saved count",
    description = "Shows how many collections and videos you have at the top of the Collections page. " +
        "On by default. Turn it off in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(collectionListHookPatch, favoritesLibraryPatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute {
        enable("enableCollectionTotals")
        CollectionListViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p1 .. p1}, Lapp/czyeru/extension/tiktok/playlists/CollectionTotals;->" +
                "onListViewCreated(Landroid/view/View;)V",
        )
    }
}

@Suppress("unused")
val exportFavoritesPatch = bytecodePatch(
    name = "Export your favorites",
    description = "Adds a button in Erudite settings > Collections that saves your scanned favorites to " +
        "Downloads as a CSV or JSON file.",
    default = true,
) {
    dependsOn(favoritesLibraryPatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute { enable("enableExportFavorites") }
}

@Suppress("unused")
val findDuplicatesPatch = bytecodePatch(
    name = "Find duplicates",
    description = "Adds a button in Erudite settings > Collections that lists scanned videos that are in two or " +
        "more collections. It never removes anything.",
    default = true,
) {
    dependsOn(favoritesLibraryPatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute { enable("enableFindDuplicates") }
}

@Suppress("unused")
val exportCollectionPatch = bytecodePatch(
    name = "Export a collection",
    description = "Adds Export to the menu you get by holding a collection card. It saves that collection to " +
        "Downloads as a CSV or JSON file, read live, or from the last favorites scan when TikTok does not answer.",
    default = true,
) {
    dependsOn(collectionCardLabelPatch, favoritesLibraryPatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute { enable("enableExportCollection") }
}
