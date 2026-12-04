package app.czyeru.patches.tiktok.misc.playlists

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/czyeru/extension/tiktok/playlists/CollectionCardCountPatch;"

/** Shows the corner label on every card. Shared by the count and pin patches, so it is added once. */
internal val collectionCardLabelPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch)

    execute {
        CollectionListBindViewHolderFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p2}, $EXTENSION_CLASS_DESCRIPTOR->" +
                "onBindCell(Ljava/lang/Object;Ljava/lang/Object;I)V",
        )
    }
}

@Suppress("unused")
val collectionCardCountPatch = bytecodePatch(
    name = "Collection card video count",
    description = "Shows how many videos a collection has in the top corner of its card on the " +
        "Collections page, in two and three column grids. On by default. Turn it off in " +
        "Erudite settings > Collections.",
    default = true,
) {
    dependsOn(collectionCardLabelPatch)

    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableCollectionCardCount()V",
        )
    }
}
