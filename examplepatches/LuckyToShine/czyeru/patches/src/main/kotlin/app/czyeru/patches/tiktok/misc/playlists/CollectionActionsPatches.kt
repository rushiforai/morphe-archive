package app.czyeru.patches.tiktok.misc.playlists

import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.favorites.CollectRequestFingerprint
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.patches.tiktok.privacy.favoritesServicePatch
import app.czyeru.patches.tiktok.privacy.unavailableFavoritesServicePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch

private const val DEFAULT_COLLECTION = "Lapp/czyeru/extension/tiktok/favorites/DefaultCollection;"
private const val FUNCTION2 = "Lkotlin/jvm/functions/Function2;"

private fun BytecodePatchContext.enable(name: String) = SettingsStatusLoadFingerprint.method.addInstruction(
    0,
    "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->$name()V",
)

@Suppress("unused")
val collectionCoversPatch = bytecodePatch(
    name = "Custom collection covers",
    description = "Hold a collection's card to put your own picture on it. The picture stays on this phone. " +
        "On by default. Turn it off in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(collectionCardLabelPatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute { enable("enableCollectionCovers") }
}

@Suppress("unused")
val defaultCollectionPatch = bytecodePatch(
    name = "Default collection",
    description = "Hold one of your collections and choose \"Save new favorites here\" to also save every new " +
        "favorite there. Off until you turn it on in Erudite settings > Collections and choose a collection.",
    default = true,
) {
    dependsOn(collectionCardLabelPatch, favoritesServicePatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute {
        enable("enableDefaultCollection")
        CollectRequestFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p5}, $DEFAULT_COLLECTION->wrapSuccess(Ljava/lang/Object;Ljava/lang/String;ZLjava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p5
                check-cast p5, $FUNCTION2
            """,
        )
    }
}

@Suppress("unused")
val removeUnavailableFavoritesPatch = bytecodePatch(
    name = "Remove unavailable favorites",
    description = "Adds a button in Erudite settings > Collections that takes deleted and private videos out " +
        "of your Favorites. It asks first, because this cannot be undone.",
    default = true,
) {
    dependsOn(sharedExtensionPatch, unavailableFavoritesServicePatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute { enable("enableRemoveUnavailable") }
}

@Suppress("unused")
val downloadCollectionPatch = bytecodePatch(
    name = "Download a collection",
    description = "Adds a button inside a collection that downloads up to 200 of its videos, one by one with " +
        "pauses. On by default. Turn it off in Erudite settings > Collections.",
    default = true,
) {
    dependsOn(collectionContentButtonsPatch)
    compatibleWith(*AppCompatibilities.tiktok48())
    execute { enable("enableDownloadCollection") }
}
