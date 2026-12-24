package semicoloncolonel.mobilestream.patches.walmart.lists

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.walmart.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Shopping list tools: improvements to the list screens, one option each.
// Each option is a dependency that runs only when its option is on.
//
// Built on R2bEEaton's walmart-morphe and Mlkem's Walmart Canada patches
// (GPL-3.0). Each part names the code it adapts.
// ─────────────────────────────────────────────────────────────────────────────

internal const val LIST_ROWS = "Lsemicoloncolonel/mobilestream/extension/walmart/ListRows;"

@Suppress("unused")
val shoppingListToolsPatch: BytecodePatch = bytecodePatch(
    name = "Shopping list tools",
    description = "Improves shopping lists with the tools you choose in the patch options.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(openListsFirstPatch, findItemPatch, listRowDetailsPatch, unitPricesPatch, hideShopTabPatch)
    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "listsFirst",
        default = true,
        title = "Open Lists first",
        description = "Opens the Lists tab instead of Reorder when you tap My Items.",
    )
    booleanOption(
        key = "findItem",
        default = true,
        title = "Find item on linked items",
        description = "Shows Find item on list items that are already linked to a product, so you can link a different one.",
    )
    booleanOption(
        key = "stock",
        default = true,
        title = "Stock status",
        description = "Shows whether each list item is in stock, as Walmart reports it. It does not show how many are left.",
    )
    booleanOption(
        key = "saleEnds",
        default = true,
        title = "Sale end dates",
        description = "Makes the date a sale ends larger and bold on list items that have one.",
    )
    booleanOption(
        key = "unitPrices",
        default = true,
        title = "Larger unit prices",
        description = "Makes the price per ounce, pound, or count larger and bold, so items are easier to compare.",
    )
    booleanOption(
        key = "hideShop",
        default = false,
        title = "Hide the Shop tab",
        description = "Removes the Shop tab from the bottom bar, and the app opens on My Items. Links into Shop still open it.",
    )
}
