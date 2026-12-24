package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.walmart.shared.Constants
import semicoloncolonel.mobilestream.patches.walmart.shared.ListRowBindFingerprint
import semicoloncolonel.mobilestream.patches.walmart.shared.insertBeforeEachReturn

// ─────────────────────────────────────────────────────────────────────────────
// Price history: saves the prices the app shows, on the phone only, and shows
// how they changed.
//
// Adapted from Mlkem's Walmart Canada patches, priceHistory (GPL-3.0):
// https://github.com/Mlkem/Morphe/blob/f12eeb8/patches/src/main/kotlin/app/canada/patches/CanadaPatches.kt
// Changed for Walmart US: list prices come from the shared list row binder.
// Search and browse prices come from the static binders of the grid and list
// product tiles (M1 and w1 in 26.38, e2 and b2 in 26.42.3). Each takes the
// tile, then its model, and its parameters include kotlin.Pair and a Map, so
// they are matched by that shape instead of by name. The list's settings
// sheet, ListsSettingsFragment, gets a Price history row when it is created.
// ─────────────────────────────────────────────────────────────────────────────

private const val PRICE_HISTORY = "Lsemicoloncolonel/mobilestream/extension/walmart/PriceHistory;"
private const val PRODUCT_TILE = "Lcom/walmart/glass/ui/product/tile/"

internal class ProductTileBindFingerprint(tile: String) : Fingerprint(
    definingClass = "$PRODUCT_TILE$tile;",
    returnType = "V",
    custom = { method, classDef ->
        val params = method.parameterTypes.map { it.toString() }
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            params.firstOrNull() == classDef.type &&
            params.size > 2 &&
            params[1].startsWith(PRODUCT_TILE) &&
            "Lkotlin/Pair;" in params &&
            params.any { it == "Ljava/util/Map;" || it == "Ljava/util/LinkedHashMap;" }
    },
)

private object ListSettingsViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/walmart/glass/lists/view/lists/ListsSettingsFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

private val GridTileBindFingerprint = ProductTileBindFingerprint("GridProductTileView")
private val LargeListTileBindFingerprint = ProductTileBindFingerprint("LargeListProductTileView")

@Suppress("unused")
val priceHistoryPatch: BytecodePatch = bytecodePatch(
    name = "Price history",
    description = "Saves the prices you see in the app, on your phone only, and shows how they changed. " +
        "Nothing is uploaded. History starts when you install the patch.",
    default = false,
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    val recordLists by booleanOption(
        key = "recordLists",
        default = true,
        title = "Save prices from lists",
        description = "Saves the price of each item in your lists when you open them.",
    )
    val recordBrowse by booleanOption(
        key = "recordBrowse",
        default = true,
        title = "Save prices from search",
        description = "Saves the price of each product you see in search and browse, when the tile shows that exact price.",
    )

    execute {
        val row = if (recordLists == true) "listRow" else "listRowView"
        ListRowBindFingerprint.method.insertBeforeEachReturn(
            "invoke-static/range { p0 .. p1 }, $PRICE_HISTORY->$row(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        ListSettingsViewCreatedFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $PRICE_HISTORY->settingsSheet(Landroid/view/View;)V",
        )

        if (recordBrowse == true) {
            for (bind in listOf(GridTileBindFingerprint, LargeListTileBindFingerprint)) {
                bind.method.addInstructions(
                    0,
                    "invoke-static/range { p0 .. p1 }, $PRICE_HISTORY->browseTile(Landroid/view/View;Ljava/lang/Object;)V",
                )
            }
        }
    }
}
